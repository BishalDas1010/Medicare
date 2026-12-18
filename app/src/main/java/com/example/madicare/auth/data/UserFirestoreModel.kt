package com.example.madicare.auth.data

/**
 * Data Transfer Object for storing user profiles in Cloud Firestore at users/{uid}.
 */
data class UserFirestoreModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String? = null,
    val isAnonymous: Boolean = false,
    val providers: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
