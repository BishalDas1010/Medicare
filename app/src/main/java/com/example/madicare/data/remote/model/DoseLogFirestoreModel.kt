package com.example.madicare.data.remote.model

data class DoseLogFirestoreModel(
    val doseLogId: String = "",
    val medicineId: Long = 0L,
    val profileId: Long = 0L,
    val scheduledTime: String = "",
    val status: String = "PENDING", // TAKEN, PENDING, MISSED, SKIPPED
    val takenAt: Long? = null,
    val recordedBy: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val timezone: String = "",
    val notes: String = "",
    val syncId: String = ""
)
