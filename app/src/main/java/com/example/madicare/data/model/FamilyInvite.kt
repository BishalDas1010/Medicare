package com.example.madicare.data.model

data class FamilyInvite(
    val inviteId: String = "",
    val caregiverUid: String = "",
    val patientUid: String = "",
    val nickname: String = "",
    val email: String = "",
    val codeHash: String = "",
    val expiresAt: Long = 0L,
    val status: String = "PENDING" // PENDING, ACCEPTED, REVOKED
)
