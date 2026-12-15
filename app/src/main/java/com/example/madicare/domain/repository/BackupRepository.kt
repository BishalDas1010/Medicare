package com.example.madicare.domain.repository

import com.example.madicare.domain.model.BackupStatus
import kotlinx.coroutines.flow.StateFlow

interface BackupRepository {
    val backupStatus: StateFlow<BackupStatus>
    suspend fun performBackup(): Result<Unit>
    suspend fun performRestore(): Result<Unit>
    fun isAutoBackupEnabled(): Boolean
    fun setAutoBackupEnabled(enabled: Boolean)
    fun getLastBackupTime(): Long
}
