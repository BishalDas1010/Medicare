package com.example.madicare.auth.domain

import com.google.firebase.auth.FirebaseUser

/**
 * Domain representation of an authenticated Firebase user.
 */
data class UserDomainModel(
    val uid: String,
    val email: String? = null,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val isAnonymous: Boolean = false,
    val isEmailVerified: Boolean = false,
    val providerIds: List<String> = emptyList()
)

/**
 * Extension function to map FirebaseUser to UserDomainModel.
 */
fun FirebaseUser.toDomainModel(): UserDomainModel {
    val providers = providerData.mapNotNull { it.providerId }
    return UserDomainModel(
        uid = uid,
        email = email,
        displayName = displayName,
        photoUrl = photoUrl?.toString(),
        isAnonymous = isAnonymous,
        isEmailVerified = isEmailVerified,
        providerIds = providers
    )
}
