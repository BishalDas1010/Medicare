package com.example.madicare.domain.repository

import com.example.madicare.DATABASE.medicine_details
import com.example.madicare.data.model.DoseEvent
import com.example.madicare.data.model.FamilyInvite
import com.example.madicare.data.model.FamilyLink
import kotlinx.coroutines.flow.Flow

interface FamilyLinkRepository {
    suspend fun createInviteCode(nickname: String): Result<String>
    suspend fun findInvite(email: String, code: String): Result<FamilyInvite?>
    suspend fun acceptInvite(inviteId: String): Result<Unit>
    suspend fun revokeAccess(caregiverUid: String): Result<Unit>
    suspend fun removeFamilyMember(patientUid: String): Result<Unit>
    fun observeFamilyMembers(): Flow<List<FamilyLink>>
    fun observeDoseEvents(patientUid: String, range: Long): Flow<List<DoseEvent>>
    fun getMedicines(patientUid: String): Flow<List<medicine_details>>
}
