package com.example.madicare.DATABASE

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "dose_logs",
    indices = [Index("medicineId"), Index("profileId"), Index("syncId"), Index("dateString")]
)
data class DoseLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val doseLogId: String = UUID.randomUUID().toString(),
    val medicineId: Long,
    val profileId: Long,
    val scheduledTime: String,
    val dateString: String = "",
    val status: String = "PENDING", // TAKEN, PENDING, MISSED, SKIPPED
    val takenAt: Long? = null,
    val recordedBy: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val timezone: String = java.util.TimeZone.getDefault().id,
    val notes: String = "",
    val syncId: String = UUID.randomUUID().toString(),
    val isDeleted: Boolean = false
)
