package com.example.madicare.domain.model

sealed interface BackupStatus {
    object Idle : BackupStatus
    data class InProgress(val progressMessage: String) : BackupStatus
    data class Success(val message: String, val timestamp: Long) : BackupStatus
    data class Error(val errorMessage: String) : BackupStatus
}
