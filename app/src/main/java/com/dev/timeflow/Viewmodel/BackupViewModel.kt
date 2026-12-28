package com.dev.timeflow.Viewmodel

import android.content.Context
import android.net.Uri
import androidx.core.app.NotificationManagerCompat
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.timeflow.Data.Model.NotificationAlarmManagerModel
import com.dev.timeflow.Data.Repo.BackupRepo
import com.dev.timeflow.Data.Repo.EventRepo
import com.dev.timeflow.Data.Repo.RestoreMode
import com.dev.timeflow.Data.Repo.TaskRepo
import com.dev.timeflow.Data.Repo.TimeFlowBackup
import com.dev.timeflow.Managers.notification.AlarmKeys
import com.dev.timeflow.Managers.notification.TimeFlowAlarmManagerService
import com.dev.timeflow.View.Widget.EventProgress.EventProgress
import com.dev.timeflow.View.Widget.MonthProgress.MonthProgress
import com.dev.timeflow.View.Widget.WeekProgress.WeekProgress
import com.dev.timeflow.View.Widget.YearProgress.YearProgress
import com.dev.timeflow.View.Widget.countDown.CountDownWidget
import com.dev.timeflow.View.utils.toHour
import com.dev.timeflow.View.utils.toLocalDate
import com.dev.timeflow.View.utils.toMinute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class BackupUiState(
    val isBusy: Boolean = false,
    val pendingImport: TimeFlowBackup? = null,
    val message: String? = null,
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupRepository: BackupRepo,
    private val eventRepo: EventRepo,
    private val taskRepo: TaskRepo,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun discardPendingImport() {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(pendingImport = null) }
    }

    fun exportBackup(uri: Uri) {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, message = null) }
            try {
                val summary = withContext(Dispatchers.IO) {
                    backupRepository.exportBackup(uri)
                }
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        message = "Backup saved: ${summary.events} events, " +
                            "${summary.tasks} tasks, ${summary.countdowns} countdowns.",
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        message = e.message ?: "Couldn't save the backup file.",
                    )
                }
            }
        }
    }

    fun prepareImport(uri: Uri) {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, message = null) }
            try {
                val backup = withContext(Dispatchers.IO) {
                    backupRepository.readBackup(uri)
                }
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        pendingImport = backup,
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        message = e.message ?: "Couldn't read the backup file.",
                    )
                }
            }
        }
    }

    fun restoreBackup(mode: RestoreMode) {
        val pending = _uiState.value.pendingImport ?: return
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, message = null) }
            try {
                val oldTaskIds = taskRepo.getAllTasks().first().map { it.id }
                val oldEventIds = eventRepo.getAllEvents().first().map { it.id }
                val summary = withContext(Dispatchers.IO) {
                    backupRepository.restoreBackup(pending, mode)
                }
                try {
                    refreshAfterRestore(oldEventIds = oldEventIds, oldTaskIds = oldTaskIds)
                } catch (e: Exception) {
                    android.util.Log.e(
                        "BackupViewModel",
                        "Backup restored, but refreshing reminders/widgets failed",
                        e,
                    )
                }
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        pendingImport = null,
                        message = "Restored ${summary.events} events, " +
                            "${summary.tasks} tasks, ${summary.countdowns} countdowns.",
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        message = e.message ?: "Couldn't restore the backup file.",
                    )
                }
            }
        }
    }

    /**
     * Drops reminders that belonged to rows the restore removed, re-schedules every
     * future reminder now in the database, and re-renders the widgets.
     */
    private suspend fun refreshAfterRestore(oldEventIds: List<Long>, oldTaskIds: List<Long>) {
        val alarmManager = TimeFlowAlarmManagerService(context = context)
        val notifications = NotificationManagerCompat.from(context)

        oldTaskIds.forEach { id ->
            alarmManager.cancel(AlarmKeys.TYPE_TASK, id)
            notifications.cancel(AlarmKeys.reminderNotificationId(AlarmKeys.TYPE_TASK, id))
        }
        oldEventIds.forEach { id ->
            alarmManager.cancel(AlarmKeys.TYPE_EVENT, id)
            notifications.cancel(AlarmKeys.reminderNotificationId(AlarmKeys.TYPE_EVENT, id))
        }

        val startDay = LocalDate.now()
            .atStartOfDay().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val taskModels = taskRepo.getTaskForScheduling(start = startDay).first().mapNotNull { task ->
            val time = task.taskTime ?: return@mapNotNull null
            NotificationAlarmManagerModel(
                id = task.id,
                title = task.name,
                type = AlarmKeys.TYPE_TASK,
                hour = time.toHour(),
                minute = time.toMinute(),
                localDate = time.toLocalDate(),
            )
        }

        val eventModels = eventRepo.getEventsForNotification(start = startDay).first().map { event ->
            NotificationAlarmManagerModel(
                id = event.id,
                title = event.name,
                type = AlarmKeys.TYPE_EVENT,
                startTime = event.eventStartTime,
                endTime = event.eventEndTime,
                hour = event.eventNotificationTime.toHour(),
                minute = event.eventNotificationTime.toMinute(),
                localDate = event.eventNotificationTime.toLocalDate(),
            )
        }

        alarmManager.scheduleAll(taskModels + eventModels)
        refreshWidgets()
    }

    private suspend fun refreshWidgets() {
        val glanceManager = GlanceAppWidgetManager(context)
        glanceManager.getGlanceIds(WeekProgress::class.java).forEach {
            WeekProgress().update(context, it)
        }
        glanceManager.getGlanceIds(MonthProgress::class.java).forEach {
            MonthProgress().update(context, it)
        }
        glanceManager.getGlanceIds(YearProgress::class.java).forEach {
            YearProgress().update(context, it)
        }
        glanceManager.getGlanceIds(CountDownWidget::class.java).forEach {
            CountDownWidget().update(context, it)
        }
        glanceManager.getGlanceIds(EventProgress::class.java).forEach {
            EventProgress().update(context, it)
        }
    }
}
