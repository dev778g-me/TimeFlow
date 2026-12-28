package com.dev.timeflow.Data.Repo

import android.content.Context
import android.net.Uri
import com.dev.timeflow.Data.Dao.CountdownDao
import com.dev.timeflow.Data.Dao.EventDao
import com.dev.timeflow.Data.Dao.TaskDao
import com.dev.timeflow.Data.Model.CountDown
import com.dev.timeflow.Data.Model.Events
import com.dev.timeflow.Data.Model.Tasks
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** The JSON file we write out and read back in. */
@Serializable
data class TimeFlowBackup(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val events: List<Events> = emptyList(),
    val tasks: List<Tasks> = emptyList(),
    val countdowns: List<CountDown> = emptyList(),
)

/** How many rows a backup holds or a restore brought in. */
data class BackupSummary(
    val events: Int,
    val tasks: Int,
    val countdowns: Int,
)

enum class RestoreMode {
    /** Keep current data and add the backup rows that are not already there. */
    MERGE,

    /** Wipe current data and load the backup as it is. */
    REPLACE,
}

class BackupRepo @Inject constructor(
    @ApplicationContext private val context: Context,
    private val eventDao: EventDao,
    private val taskDao: TaskDao,
    private val countdownDao: CountdownDao,
) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    /** Writes every event, task and countdown to the given document. */
    suspend fun exportBackup(uri: Uri): BackupSummary {
        val backup = TimeFlowBackup(
            exportedAt = System.currentTimeMillis(),
            events = eventDao.getAllEvents().first(),
            tasks = taskDao.getAllTasks().first(),
            countdowns = countdownDao.getAll().first(),
        )
        val text = json.encodeToString(TimeFlowBackup.serializer(), backup)
        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Couldn't open the backup file.")
        output.use { it.write(text.toByteArray(Charsets.UTF_8)) }
        return BackupSummary(
            events = backup.events.size,
            tasks = backup.tasks.size,
            countdowns = backup.countdowns.size,
        )
    }

    /** Reads and validates a backup file. Throws when the file is not a TimeFlow backup. */
    suspend fun readBackup(uri: Uri): TimeFlowBackup {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Couldn't open the backup file.")
        val text = input.use { it.readBytes().toString(Charsets.UTF_8) }
        return json.decodeFromString(TimeFlowBackup.serializer(), text)
    }

    /** Puts a backup into the database. Returns how many rows actually landed. */
    suspend fun restoreBackup(backup: TimeFlowBackup, mode: RestoreMode): BackupSummary {
        return when (mode) {
            RestoreMode.REPLACE -> {
                eventDao.deleteAll()
                taskDao.deleteAll()
                countdownDao.deleteAll()
                backup.events.forEach { eventDao.insertEvent(it) }
                backup.tasks.forEach { taskDao.insertTask(it) }
                backup.countdowns.forEach { countdownDao.insert(it) }
                BackupSummary(
                    events = backup.events.size,
                    tasks = backup.tasks.size,
                    countdowns = backup.countdowns.size,
                )
            }

            RestoreMode.MERGE -> {
                val eventIds = eventDao.getAllEvents().first().map { it.id }.toSet()
                val taskIds = taskDao.getAllTasks().first().map { it.id }.toSet()
                val countdownIds = countdownDao.getAll().first().map { it.id }.toSet()

                val newEvents = backup.events.filter { it.id !in eventIds }
                val newTasks = backup.tasks.filter { it.id !in taskIds }
                val newCountdowns = backup.countdowns.filter { it.id !in countdownIds }

                newEvents.forEach { eventDao.insertEvent(it) }
                newTasks.forEach { taskDao.insertTask(it) }
                newCountdowns.forEach { countdownDao.insert(it) }
                BackupSummary(
                    events = newEvents.size,
                    tasks = newTasks.size,
                    countdowns = newCountdowns.size,
                )
            }
        }
    }
}
