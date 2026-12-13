package com.example.madicare.Setting.settings.Profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.DATABASE.MedicareRepository
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.R
import com.example.madicare.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
    val isGuest: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: MedicareRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = repository.userProfile
        .map { profile ->
            ProfileUiState(
                firstName = profile?.person_Frist_nameval ?: "Bishal",
                lastName = profile?.person_Last_name ?: "Das",
                email = profile?.emailaddress ?: "bishal@example.com",
                phoneNumber = profile?.phoneNumber ?: "",
                profilePhotoRes = profile?.profile_photo ?: R.drawable.user,
                isGuest = authRepository.currentUser?.isAnonymous == true,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileUiState(isLoading = true)
        )

    fun updateProfilePhoto(photoRes: Int) {
        viewModelScope.launch {
            val existing = repository.userProfile.firstOrNull() ?: ProfileEntity(
                id = 1L,
                person_Frist_nameval = uiState.value.firstName,
                person_Last_name = uiState.value.lastName,
                emailaddress = uiState.value.email,
                phoneNumber = uiState.value.phoneNumber,
                profile_photo = photoRes
            )
            repository.insertProfile(existing.copy(profile_photo = photoRes))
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
                profile_photo = uiState.value.profilePhotoRes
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
