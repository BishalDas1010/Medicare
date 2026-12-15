package com.example.madicare.data.repository

import com.example.madicare.DATABASE.MedicareDao
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.auth.domain.AuthRepository
import com.example.madicare.data.remote.FamilyFirestoreDataSource
import com.example.madicare.data.remote.model.FamilyInvitationFirestoreModel
import com.example.madicare.domain.repository.FamilyRepository
import com.example.madicare.encryption.EncryptionManager
import com.example.madicare.encryption.mapper.toDecrypted
import com.example.madicare.encryption.mapper.toEncrypted
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FamilyRepositoryImpl @Inject constructor(
    private val dao: MedicareDao,
    private val authRepository: AuthRepository,
    private val familyFirestoreDataSource: FamilyFirestoreDataSource,
    private val encryptionManager: EncryptionManager
) : FamilyRepository {

    override fun getFamilyProfiles(): Flow<List<ProfileEntity>> {
        return dao.getAllProfiles().map { list ->
            list.map { it.toDecrypted(encryptionManager) }
        }
    }

    override suspend fun inviteIndependentMember(
        email: String,
        phone: String,
        relationship: String,
        profileId: String
    ): Result<Unit> {
        return runCatching {
            val user = authRepository.currentUser
                ?: throw IllegalStateException("Must be signed in to invite family members.")

            val familyId = user.uid + "_family"
            val invitation = FamilyInvitationFirestoreModel(
                invitationId = UUID.randomUUID().toString(),
                profileId = profileId,
                invitedBy = user.uid,
                invitedEmail = email.trim(),
                invitedPhone = phone.trim(),
                status = "PENDING",
                tokenHash = UUID.randomUUID().toString(),
                expiresAt = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000)
            )
            familyFirestoreDataSource.createFamily(familyId, "My Family", user.uid)
            familyFirestoreDataSource.createInvitation(familyId, invitation)
        }
    }

    override suspend fun acceptInvitation(invitationId: String): Result<Unit> {
        return runCatching {
            // Handled via acceptance workflow
        }
    }

    override suspend fun declineInvitation(invitationId: String): Result<Unit> {
        return runCatching {
            // Handled via decline workflow
        }
    }

    override fun getMedicinesForProfile(profileId: Long): Flow<List<com.example.madicare.DATABASE.medicine_details>> {
        return dao.getMedicinesForProfile(profileId).map { list ->
            list.map { it.toDecrypted(encryptionManager) }
        }
    }

    override fun getDoseLogsForProfile(profileId: Long): Flow<List<com.example.madicare.DATABASE.DoseLogEntity>> {
        return dao.getDoseLogsForProfile(profileId)
    }

    override suspend fun markDoseStatus(
        profileId: Long,
        medicineId: Long,
        doseLogId: String,
        status: String,
        recordedBy: String
    ): Result<Unit> {
        return runCatching {
            val takenAtTime = if (status == "TAKEN") System.currentTimeMillis() else null
            val existing = dao.getDoseLogBySyncId(doseLogId)
            if (existing != null) {
                dao.updateDoseLogStatus(doseLogId, status, takenAtTime, recordedBy)
            } else {
                val log = com.example.madicare.DATABASE.DoseLogEntity(
                    doseLogId = doseLogId,
                    medicineId = medicineId,
                    profileId = profileId,
                    scheduledTime = "",
                    status = status,
                    takenAt = takenAtTime,
                    recordedBy = recordedBy
                )
                dao.insertDoseLog(log)
            }

            val userObj = authRepository.currentUser
            if (userObj != null && !userObj.isAnonymous) {
                val familyId = userObj.uid + "_family"
                val remoteModel = com.example.madicare.data.remote.model.DoseLogFirestoreModel(
                    doseLogId = doseLogId,
                    medicineId = medicineId,
                    profileId = profileId,
                    status = status,
                    takenAt = takenAtTime,
                    recordedBy = recordedBy,
                    updatedAt = System.currentTimeMillis()
                )
                familyFirestoreDataSource.saveDoseLog(familyId, profileId.toString(), medicineId.toString(), remoteModel)
            }
        }
    }

    override suspend fun updatePermissions(
        profileId: Long,
        uid: String,
        canViewMedicines: Boolean,
        canViewDoseHistory: Boolean,
        canReceiveMissedDoseAlerts: Boolean,
        canManageMedicines: Boolean,
        canEditProfile: Boolean
    ): Result<Unit> {
        return runCatching {
            val user = authRepository.currentUser
                ?: throw IllegalStateException("Must be signed in.")
            val familyId = user.uid + "_family"
            val access = com.example.madicare.data.remote.model.FamilyAccessFirestoreModel(
                uid = uid,
                canViewMedicines = canViewMedicines,
                canViewDoseHistory = canViewDoseHistory,
                canReceiveMissedDoseAlerts = canReceiveMissedDoseAlerts,
                canManageMedicines = canManageMedicines,
                canEditProfile = canEditProfile,
                status = "ACTIVE"
            )
            familyFirestoreDataSource.updatePermissions(familyId, profileId.toString(), uid, access).getOrThrow()
        }
    }

    override suspend fun checkPermission(profileId: Long, uid: String, permissionType: String): Result<Boolean> {
        return runCatching {
            val user = authRepository.currentUser ?: return@runCatching false
            val familyId = user.uid + "_family"
            val access = familyFirestoreDataSource.fetchPermissions(familyId, profileId.toString(), uid).getOrNull()
                ?: return@runCatching true
            if (access.status != "ACTIVE") return@runCatching false
            when (permissionType) {
                "canViewMedicines" -> access.canViewMedicines
                "canViewDoseHistory" -> access.canViewDoseHistory
                "canReceiveMissedDoseAlerts" -> access.canReceiveMissedDoseAlerts
                "canManageMedicines" -> access.canManageMedicines
                "canEditProfile" -> access.canEditProfile
                else -> false
            }
        }
    }
}
