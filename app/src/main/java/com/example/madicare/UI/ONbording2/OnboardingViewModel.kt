package com.example.madicare.UI.ONbording2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.Data.StartupPreferencesHelper
import com.example.madicare.DATABASE.MedicareRepository
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.DATABASE.HealthInfoEntity
import com.example.madicare.encryption.EncryptionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// --- Data Models ---
data class ProfileData(
    val fullName: String = "",
    val email: String = "",
    val dob: String = ""
)

data class HealthData(
    val bloodGroup: String = "",
    val allergies: String = "",
    val healthConditions: String = "",
    val emergencyContact: String = ""
)

data class PreferencesData(
    val notificationsEnabled: Boolean = true,
    val alarmSound: String = "Gentle Bell",
    val vibrationEnabled: Boolean = true,
    val language: String = "English"
)

// --- UI State ---
data class OnboardingUiState(
    val profile: ProfileData = ProfileData(),
    val health: HealthData = HealthData(),
    val preferences: PreferencesData = PreferencesData(),
    val isSetupComplete: Boolean = false
)

// --- ViewModel ---
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val repository: MedicareRepository,
    private val encryptionManager: EncryptionManager,
    private val prefs: StartupPreferencesHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = repository.userProfile.firstOrNull()
            if (profile != null && profile.person_Frist_nameval.isNotBlank() &&
                profile.person_Frist_nameval != "user frist name" &&
                profile.person_Frist_nameval != "User"
            ) {
                prefs.isProfileSetupDone = true
                _uiState.update { it.copy(isSetupComplete = true) }
            }
        }
    }

    // Profile Updates
    fun onFullNameChange(name: String) {
        _uiState.update { it.copy(profile = it.profile.copy(fullName = name)) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(profile = it.profile.copy(email = email)) }
    }

    fun onDobChange(dob: String) {
        _uiState.update { it.copy(profile = it.profile.copy(dob = dob)) }
    }

    // Health Updates
    fun onBloodGroupChange(bloodGroup: String) {
        _uiState.update { it.copy(health = it.health.copy(bloodGroup = bloodGroup)) }
    }

    fun onAllergiesChange(allergies: String) {
        _uiState.update { it.copy(health = it.health.copy(allergies = allergies)) }
    }

    fun onHealthConditionsChange(conditions: String) {
        _uiState.update { it.copy(health = it.health.copy(healthConditions = conditions)) }
    }

    fun onEmergencyContactChange(contact: String) {
        _uiState.update { it.copy(health = it.health.copy(emergencyContact = contact)) }
    }

    // Preferences Updates
    fun onNotificationsToggle(enabled: Boolean) {
        _uiState.update { it.copy(preferences = it.preferences.copy(notificationsEnabled = enabled)) }
    }

    fun onVibrationToggle(enabled: Boolean) {
        _uiState.update { it.copy(preferences = it.preferences.copy(vibrationEnabled = enabled)) }
    }

    fun onAlarmSoundChange(sound: String) {
        _uiState.update { it.copy(preferences = it.preferences.copy(alarmSound = sound)) }
    }

    fun onLanguageChange(language: String) {
        _uiState.update { it.copy(preferences = it.preferences.copy(language = language)) }
    }

    // Complete Setup & Save to Database
    fun completeSetup() {
        viewModelScope.launch {
            val currentState = _uiState.value
            val nameParts = currentState.profile.fullName.trim().split(" ", limit = 2)
            val firstName = nameParts.firstOrNull()?.ifBlank { "User" } ?: "User"
            val lastName = nameParts.getOrNull(1) ?: ""

            // 1. Save Profile Entity
            val existingProfile = repository.userProfile.firstOrNull()
            val profileEntity = ProfileEntity(
                id = 1L,
                person_Frist_nameval = firstName,
                person_Last_name = lastName,
                emailaddress = currentState.profile.email.ifBlank { existingProfile?.emailaddress ?: "" },
                date_ofbrith = currentState.profile.dob.ifBlank { null },
                bloodGroup = currentState.health.bloodGroup.ifBlank { null },
                allergies = null,
                health_conditon = currentState.health.healthConditions.ifBlank { null },
                emergencyNumber = currentState.health.emergencyContact.ifBlank { null },
                phoneNumber = existingProfile?.phoneNumber ?: "",
                profile_photo = existingProfile?.profile_photo
            )
            repository.insertProfile(profileEntity)

            // 2. Save Health Info Entity
            val healthInfoEntity = HealthInfoEntity(
                userId = 1L,
                bloodGroup = currentState.health.bloodGroup.ifBlank { null },
                height = null,
                weight = null,
                knownAllergies = currentState.health.allergies.ifBlank { null },
                existingMedicineCondition = currentState.health.healthConditions.ifBlank { null }
            )
            repository.insertHealthInfo(healthInfoEntity)

            prefs.isProfileSetupDone = true
            _uiState.update { it.copy(isSetupComplete = true) }
        }
    }
}
