package com.example.madicare.domain.repository

import com.example.madicare.DATABASE.DoseLogEntity
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.DATABASE.medicine_details
import kotlinx.coroutines.flow.Flow

interface FamilyRepository {
    fun getFamilyProfiles(): Flow<List<ProfileEntity>>
    fun getMedicinesForProfile(profileId: Long): Flow<List<medicine_details>>
    fun getDoseLogsForProfile(profileId: Long): Flow<List<DoseLogEntity>>
    suspend fun inviteIndependentMember(email: String, phone: String, relationship: String, profileId: String): Result<Unit>
    suspend fun acceptInvitation(invitationId: String): Result<Unit>
    suspend fun declineInvitation(invitationId: String): Result<Unit>
    suspend fun markDoseStatus(profileId: Long, medicineId: Long, doseLogId: String, status: String, recordedBy: String): Result<Unit>
    suspend fun updatePermissions(profileId: Long, uid: String, canViewMedicines: Boolean, canViewDoseHistory: Boolean, canReceiveMissedDoseAlerts: Boolean, canManageMedicines: Boolean, canEditProfile: Boolean): Result<Unit>
    suspend fun checkPermission(profileId: Long, uid: String, permissionType: String): Result<Boolean>
}
