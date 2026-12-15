package com.example.madicare.data.remote.model

data class FamilyProfileFirestoreModel(
    val profileId: String = "",
    val name: String = "",
    val relationship: String = "",
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val bloodGroup: String? = null,
    val profileType: String = "DEPENDENT", // "DEPENDENT" or "INDEPENDENT"
    val linkedUid: String? = null,
    val createdBy: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class FamilyAccessFirestoreModel(
    val uid: String = "",
    val role: String = "VIEWER", // "OWNER", "EDITOR", "VIEWER"
    val canViewMedicines: Boolean = true,
    val canViewDoseHistory: Boolean = true,
    val canReceiveMissedDoseAlerts: Boolean = true,
    val canManageMedicines: Boolean = false,
    val canViewReports: Boolean = true,
    val canEditProfile: Boolean = false,
    val status: String = "ACTIVE" // "ACTIVE", "PENDING", "REVOKED"
)

data class FamilyInvitationFirestoreModel(
    val invitationId: String = "",
    val profileId: String = "",
    val invitedBy: String = "",
    val invitedEmail: String = "",
    val invitedPhone: String = "",
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "DECLINED", "EXPIRED"
    val tokenHash: String = "",
    val expiresAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
