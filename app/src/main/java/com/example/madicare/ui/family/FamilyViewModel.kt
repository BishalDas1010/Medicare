package com.example.madicare.ui.family

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.data.model.DoseEvent
import com.example.madicare.data.model.FamilyInvite
import com.example.madicare.data.model.FamilyLink
import com.example.madicare.domain.repository.FamilyLinkRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FamilyUiState(
    val selectedTab: Int = 0, // 0: I'm tracking, 1: Invited
    val familyLinks: List<FamilyLink> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,

    // Add Family Member state
    val nicknameInput: String = "",
    val generatedCode: String? = null,
    val inviteExpiresAt: Long = 0L,

    // Invited (Patient) state
    val caregiverEmailInput: String = "",
    val codeDigits: List<String> = listOf("", "", "", "", "", ""),
    val pendingInvite: FamilyInvite? = null,
    val showConfirmShareDialog: Boolean = false,

    // Selected Patient Detail state
    val selectedPatientUid: String? = null,
    val selectedPatientDoseEvents: List<DoseEvent> = emptyList(),
    val selectedPatientMedicines: List<com.example.madicare.DATABASE.medicine_details> = emptyList()
)

@HiltViewModel
class FamilyViewModel @Inject constructor(
    private val repository: FamilyLinkRepository,
    private val auth: FirebaseAuth,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(FamilyUiState())
    val uiState: StateFlow<FamilyUiState> = _uiState.asStateFlow()

    init {
        observeLinks()
    }

    private fun observeLinks() {
        viewModelScope.launch {
            repository.observeFamilyMembers().collect { links ->
                _uiState.update { it.copy(familyLinks = links) }
            }
        }
    }

    fun setSelectedTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun updateNickname(nickname: String) {
        _uiState.update { it.copy(nicknameInput = nickname) }
    }

    fun generateInviteCode() {
        viewModelScope.launch {
            val nickname = _uiState.value.nicknameInput.trim()
            if (nickname.isEmpty()) {
                _uiState.update { it.copy(errorMessage = "Please enter a nickname (e.g. Mom)") }
                return@launch
            }
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.createInviteCode(nickname)
            if (result.isSuccess) {
                val code = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generatedCode = code,
                        inviteExpiresAt = System.currentTimeMillis() + (15 * 60 * 1000L)
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to generate code"
                    )
                }
            }
        }
    }

    fun shareInviteCode() {
        val code = _uiState.value.generatedCode ?: return
        val email = auth.currentUser?.email ?: "my email"
        val text = "Join my health monitoring on Madicare.\nCaregiver Email: $email\nInvite Code: $code\n(Valid for 15 minutes)."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "Share Invite Code").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun updateCaregiverEmail(email: String) {
        _uiState.update { it.copy(caregiverEmailInput = email) }
    }

    fun updateCodeDigit(index: Int, digit: String) {
        val digits = _uiState.value.codeDigits.toMutableList()
        if (index in digits.indices) {
            digits[index] = digit.take(1)
            _uiState.update { it.copy(codeDigits = digits) }
        }
    }

    fun verifyAndFindInvite() {
        viewModelScope.launch {
            val email = _uiState.value.caregiverEmailInput.trim()
            val code = _uiState.value.codeDigits.joinToString("")
            if (email.isEmpty() || code.length < 6) {
                _uiState.update { it.copy(errorMessage = "Please enter email and full 6-digit code") }
                return@launch
            }
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.findInvite(email, code)
            if (result.isSuccess) {
                val invite = result.getOrNull()
                if (invite != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingInvite = invite,
                            showConfirmShareDialog = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Invalid or expired code."
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to verify code"
                    )
                }
            }
        }
    }

    fun acceptInvite() {
        viewModelScope.launch {
            val invite = _uiState.value.pendingInvite ?: return@launch
            _uiState.update { it.copy(isLoading = true, showConfirmShareDialog = false) }
            val result = repository.acceptInvite(invite.inviteId)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Successfully connected!",
                        caregiverEmailInput = "",
                        codeDigits = listOf("", "", "", "", "", ""),
                        pendingInvite = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to connect"
                    )
                }
            }
        }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(showConfirmShareDialog = false, pendingInvite = null) }
    }

    fun revokeAccess(caregiverUid: String) {
        viewModelScope.launch {
            repository.revokeAccess(caregiverUid)
        }
    }

    fun removeFamilyMember(patientUid: String) {
        viewModelScope.launch {
            repository.removeFamilyMember(patientUid)
        }
    }

    fun selectPatient(patientUid: String) {
        _uiState.update { it.copy(selectedPatientUid = patientUid) }
        viewModelScope.launch {
            repository.observeDoseEvents(patientUid, 7L).collect { events ->
                _uiState.update { it.copy(selectedPatientDoseEvents = events) }
            }
        }
        viewModelScope.launch {
            repository.getMedicines(patientUid).collect { meds ->
                _uiState.update { it.copy(selectedPatientMedicines = meds) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
