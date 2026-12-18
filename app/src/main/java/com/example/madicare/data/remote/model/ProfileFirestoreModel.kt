package com.example.madicare.data.remote.model

data class ProfileFirestoreModel(
    val syncId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val gender: String? = null,
    val phoneNumber: String = "",
    val emailAddress: String = "",
    val bloodGroup: String? = null,
    val dateOfBirth: String? = null,
    val allergies: String? = null,
    val healthCondition: String? = null,
    val emergencyNumber: String? = null,
    val profilePhotoUrl: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
