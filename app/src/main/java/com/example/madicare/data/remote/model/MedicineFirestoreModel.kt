package com.example.madicare.data.remote.model

data class MedicineFirestoreModel(
    val syncId: String = "",
    val medicineName: String? = null,
    val strength: String? = null,
    val dosageForm: String = "Tablet",
    val totalTabletsInPack: Int = 30,
    val remainingTablets: Int = 30,
    val quantityUnit: String = "Tablets",
    val dosePerTime: String = "1 tablet",
    val takeAmount: Int = 1,
    val timesPerDay: Int = 1,
    val howOften: String = "Every day",
    val selectedDays: String = "",
    val time: String = "8:00 AM",
    val doseTimesJson: String = "8:00 AM",
    val bottleColorIndex: Int = 0,
    val pillColorHex: Long = 0xFFFFA500,
    val treatmentDurationOption: Int = 0,
    val startDate: String = "",
    val endDate: String = "",
    val notes: String = "",
    val isTaken: Boolean = false,
    val historyLogsJson: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
