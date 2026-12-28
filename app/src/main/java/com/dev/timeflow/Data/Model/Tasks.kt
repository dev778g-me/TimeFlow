package com.dev.timeflow.Data.Model

import android.accessibilityservice.GestureDescription
import android.app.Notification
import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize
import kotlinx.serialization.Serializable

@kotlinx.parcelize.Parcelize
@Entity
@Serializable
data class Tasks(
    @PrimaryKey(autoGenerate = true)
    val id : Long,
    val name : String,
    val description: String?,
    val importance : String,
    val notification: Boolean = false,
    val isCompleted : Boolean = false,
    val taskTime : Long?,
    val createdAt : Long
): Parcelable