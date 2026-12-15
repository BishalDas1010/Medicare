package com.example.madicare.data.remote.model

data class UserSyncMetadata(
    val lastSyncedAt: Long = 0L,
    val totalMedicinesSynced: Int = 0,
    val isAutoBackupEnabled: Boolean = true,
    val appVersion: String = "1.0"
)
