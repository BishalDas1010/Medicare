package com.example.madicare.data.repository

import com.example.madicare.auth.domain.AuthRepository
import com.example.madicare.data.local.LocalBackupDataSource
import com.example.madicare.data.remote.FirebaseBackupDataSource
import com.example.madicare.data.remote.model.UserSyncMetadata
import com.example.madicare.data.remote.model.toFirestoreModel
import com.example.madicare.data.remote.model.toLocalEntity
import com.example.madicare.domain.model.BackupStatus
import com.example.madicare.domain.repository.BackupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepositoryImpl @Inject constructor(
    private val authRepository: AuthRepository,
    private val localBackupDataSource: LocalBackupDataSource,
    private val firebaseBackupDataSource: FirebaseBackupDataSource
) : BackupRepository {

    private val _backupStatus = MutableStateFlow<BackupStatus>(BackupStatus.Idle)
    override val backupStatus: StateFlow<BackupStatus> = _backupStatus.asStateFlow()

    override suspend fun performBackup(): Result<Unit> {
        val user = authRepository.currentUser
        if (user == null || user.isAnonymous) {
            val err = "Please sign in with email or Google to back up your data to the cloud."
            _backupStatus.value = BackupStatus.Error(err)
            return Result.failure(IllegalStateException(err))
        }

        val uid = user.uid
        _backupStatus.value = BackupStatus.InProgress("Reading local data...")

        return try {
            val profile = localBackupDataSource.getDecryptedProfile()
            val medicines = localBackupDataSource.getDecryptedMedicines()
            val healthInfo = localBackupDataSource.getDecryptedHealthInfo()
            val doctorVisits = localBackupDataSource.getDecryptedDoctorVisits()

            _backupStatus.value = BackupStatus.InProgress("Uploading medicines...")

            val medicineRemoteModels = medicines.map { it.toFirestoreModel() }
            val uploadMedsResult = firebaseBackupDataSource.uploadMedicines(uid, medicineRemoteModels)
            if (uploadMedsResult.isFailure) {
                val e = uploadMedsResult.exceptionOrNull() ?: Exception("Failed to upload medicines")
                _backupStatus.value = BackupStatus.Error(e.localizedMessage ?: "Upload error")
                return Result.failure(e)
            }

            if (profile != null) {
                _backupStatus.value = BackupStatus.InProgress("Uploading profile...")
                firebaseBackupDataSource.uploadProfile(uid, profile.toFirestoreModel())
            }

            if (healthInfo != null) {
                _backupStatus.value = BackupStatus.InProgress("Uploading health info...")
                firebaseBackupDataSource.uploadHealthInfo(uid, healthInfo.toFirestoreModel())
            }

            if (doctorVisits.isNotEmpty()) {
                _backupStatus.value = BackupStatus.InProgress("Uploading doctor visits...")
                val visitModels = doctorVisits.map { it.toFirestoreModel() }
                firebaseBackupDataSource.uploadDoctorVisits(uid, visitModels)
            }

            val now = System.currentTimeMillis()
            localBackupDataSource.setLastSyncedAt(now)

            val metadata = UserSyncMetadata(
                lastSyncedAt = now,
                totalMedicinesSynced = medicines.count { !it.isDeleted },
                isAutoBackupEnabled = localBackupDataSource.isAutoBackupEnabled()
            )
            firebaseBackupDataSource.updateSyncMetadata(uid, metadata)

            _backupStatus.value = BackupStatus.Success("Backup finished successfully!", now)
            Result.success(Unit)
        } catch (e: Exception) {
            _backupStatus.value = BackupStatus.Error(e.localizedMessage ?: "Backup failed")
            Result.failure(e)
        }
    }

    override suspend fun performRestore(): Result<Unit> {
        val user = authRepository.currentUser
        if (user == null || user.isAnonymous) {
            val err = "Please sign in to restore your cloud backup."
            _backupStatus.value = BackupStatus.Error(err)
            return Result.failure(IllegalStateException(err))
        }

        val uid = user.uid
        _backupStatus.value = BackupStatus.InProgress("Downloading cloud backup...")

        return try {
            val remoteMedicinesResult = firebaseBackupDataSource.fetchMedicines(uid)
            if (remoteMedicinesResult.isFailure) {
                val e = remoteMedicinesResult.exceptionOrNull() ?: Exception("Failed to fetch cloud medicines")
                _backupStatus.value = BackupStatus.Error(e.localizedMessage ?: "Restore error")
                return Result.failure(e)
            }

            val remoteMedicines = remoteMedicinesResult.getOrDefault(emptyList())
            val localMedicines = localBackupDataSource.getDecryptedMedicines()
            val localMedMap = localMedicines.associateBy { it.syncId }

            val mergedMedicines = remoteMedicines.map { remoteMed ->
                val existingLocal = localMedMap[remoteMed.syncId]
                if (existingLocal != null) {
                    if (remoteMed.updatedAt >= existingLocal.updatedAt) {
                        remoteMed.toLocalEntity(existingMediId = existingLocal.mediId)
                    } else {
                        existingLocal
                    }
                } else {
                    remoteMed.toLocalEntity(existingMediId = 0L)
                }
            }

            if (mergedMedicines.isNotEmpty()) {
                localBackupDataSource.saveMedicines(mergedMedicines)
            }

            // Restore Profile
            val remoteProfilesResult = firebaseBackupDataSource.fetchProfiles(uid)
            val remoteProfile = remoteProfilesResult.getOrNull()?.firstOrNull()
            if (remoteProfile != null) {
                val localProfile = localBackupDataSource.getDecryptedProfile()
                if (localProfile == null || remoteProfile.updatedAt >= localProfile.updatedAt) {
                    localBackupDataSource.saveProfile(remoteProfile.toLocalEntity())
                }
            }

            // Restore Health Info
            val remoteHealthInfoResult = firebaseBackupDataSource.fetchHealthInfo(uid)
            val remoteHealthInfo = remoteHealthInfoResult.getOrNull()?.firstOrNull()
            if (remoteHealthInfo != null) {
                val localHealthInfo = localBackupDataSource.getDecryptedHealthInfo()
                if (localHealthInfo == null || remoteHealthInfo.updatedAt >= localHealthInfo.updatedAt) {
                    localBackupDataSource.saveHealthInfo(remoteHealthInfo.toLocalEntity())
                }
            }

            // Restore Doctor Visits
            val remoteVisitsResult = firebaseBackupDataSource.fetchDoctorVisits(uid)
            val remoteVisits = remoteVisitsResult.getOrDefault(emptyList())
            if (remoteVisits.isNotEmpty()) {
                val localVisits = localBackupDataSource.getDecryptedDoctorVisits()
                val localVisitMap = localVisits.associateBy { it.syncId }
                val mergedVisits = remoteVisits.map { remoteVisit ->
                    val existing = localVisitMap[remoteVisit.syncId]
                    if (existing != null) {
                        if (remoteVisit.updatedAt >= existing.updatedAt) {
                            remoteVisit.toLocalEntity(existingVisitId = existing.visitId)
                        } else {
                            existing
                        }
                    } else {
                        remoteVisit.toLocalEntity(existingVisitId = 0L)
                    }
                }
                localBackupDataSource.saveDoctorVisits(mergedVisits)
            }

            val now = System.currentTimeMillis()
            localBackupDataSource.setLastSyncedAt(now)
            _backupStatus.value = BackupStatus.Success("Data restored successfully!", now)
            Result.success(Unit)
        } catch (e: Exception) {
            _backupStatus.value = BackupStatus.Error(e.localizedMessage ?: "Restore failed")
            Result.failure(e)
        }
    }

    override fun isAutoBackupEnabled(): Boolean {
        return localBackupDataSource.isAutoBackupEnabled()
    }

    override fun setAutoBackupEnabled(enabled: Boolean) {
        localBackupDataSource.setAutoBackupEnabled(enabled)
    }

    override fun getLastBackupTime(): Long {
        return localBackupDataSource.getLastSyncedAt()
    }
}
