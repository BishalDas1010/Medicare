package com.example.madicare.Setting.settings.Profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.DATABASE.MedicareRepository
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.R
import com.example.madicare.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val firstName: String = "Bishal",
    val lastName: String = "Das",
    val email: String = "bishal@example.com",
    val phoneNumber: String = "",
    val profilePhotoRes: Int = R.drawable.user,
    val profilePhotoUrl: String? = null,
    val googlePhotoUrl: String? = null,
    val isGuest: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: MedicareRepository,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut(context)
            onSignedOut()
        }
    }

    init {
        viewModelScope.launch {
            authRepository.authState.collect { user ->
                if (user?.photoUrl != null) {
                    val profile = repository.userProfile.firstOrNull()
                    if (profile != null && profile.profilePhotoUrl.isNullOrBlank()) {
                        repository.insertProfile(profile.copy(profilePhotoUrl = user.photoUrl))
                    }
                }
            }
        }
    }

    val uiState: StateFlow<ProfileUiState> = repository.userProfile
        .map { profile ->
            val user = authRepository.currentUser
            val googlePhoto = user?.photoUrl
            val photoUrl = profile?.profilePhotoUrl ?: googlePhoto

            ProfileUiState(
                firstName = profile?.person_Frist_nameval ?: user?.displayName?.split(" ")?.firstOrNull() ?: "Bishal",
                lastName = profile?.person_Last_name ?: user?.displayName?.split(" ")?.getOrNull(1) ?: "Das",
                email = profile?.emailaddress ?: user?.email ?: "bishal@example.com",
                phoneNumber = profile?.phoneNumber ?: "",
                profilePhotoRes = profile?.profile_photo ?: R.drawable.user,
                profilePhotoUrl = photoUrl,
                googlePhotoUrl = googlePhoto,
                isGuest = user?.isAnonymous == true,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileUiState(isLoading = true)
        )

    fun updateProfilePhotoUrl(photoUrl: String?) {
        viewModelScope.launch {
            val existing = repository.userProfile.firstOrNull() ?: ProfileEntity(
                id = 1L,
                person_Frist_nameval = uiState.value.firstName,
                person_Last_name = uiState.value.lastName,
                emailaddress = uiState.value.email,
                phoneNumber = uiState.value.phoneNumber,
                profile_photo = uiState.value.profilePhotoRes,
                profilePhotoUrl = photoUrl
            )
            repository.insertProfile(existing.copy(profilePhotoUrl = photoUrl))
        }
    }

    fun updateProfilePhoto(photoRes: Int) {
        viewModelScope.launch {
            val existing = repository.userProfile.firstOrNull() ?: ProfileEntity(
                id = 1L,
                person_Frist_nameval = uiState.value.firstName,
                person_Last_name = uiState.value.lastName,
                emailaddress = uiState.value.email,
                phoneNumber = uiState.value.phoneNumber,
                profile_photo = photoRes,
                profilePhotoUrl = null
            )
            repository.insertProfile(existing.copy(profile_photo = photoRes, profilePhotoUrl = null))
        }
    }

    fun updateProfileInfo(firstName: String, lastName: String, email: String, phoneNumber: String) {
        viewModelScope.launch {
            val existing = repository.userProfile.firstOrNull() ?: ProfileEntity(
                id = 1L,
                person_Frist_nameval = firstName,
                person_Last_name = lastName,
                emailaddress = email,
                phoneNumber = phoneNumber,
                profile_photo = uiState.value.profilePhotoRes,
                profilePhotoUrl = uiState.value.profilePhotoUrl
            )
            repository.insertProfile(
                existing.copy(
                    person_Frist_nameval = firstName,
                    person_Last_name = lastName,
                    emailaddress = email,
                    phoneNumber = phoneNumber
                )
            )
        }
    }
}
