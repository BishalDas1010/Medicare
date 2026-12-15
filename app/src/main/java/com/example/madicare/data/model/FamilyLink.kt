package com.example.madicare.data.model

data class FamilyLink(
    val caregiverUid: String = "",
    val patientUid: String = "",
    val nickname: String = "",
    val status: String = "ACCEPTED", // ACCEPTED, REVOKED
    val createdAt: Long = System.currentTimeMillis()
)
