package com.example.madicare.data.model

data class DoseEvent(
    val doseEventId: String = "",
    val medicineName: String = "",
    val scheduledTime: String = "",
    val status: String = "PENDING", // TAKEN, MISSED, PENDING, SKIPPED
    val takenAt: Long? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
