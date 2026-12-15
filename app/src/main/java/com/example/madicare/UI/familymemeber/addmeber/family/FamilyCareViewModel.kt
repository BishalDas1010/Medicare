package com.example.madicare.UI.familymemeber.addmeber.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.domain.repository.FamilyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FamilyCareUiState(
    val familyMembers: List<ProfileEntity> = emptyList(),
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

@HiltViewModel
class FamilyCareViewModel @Inject constructor(
    private val familyRepository: FamilyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FamilyCareUiState())
    val uiState: StateFlow<FamilyCareUiState> = _uiState.asStateFlow()

    init {
        loadFamilyMembers()
    }

    private fun loadFamilyMembers() {
        viewModelScope.launch {
            familyRepository.getFamilyProfiles().collectLatest { members ->
                _uiState.update { it.copy(familyMembers = members) }
            }
        }
    }

    fun inviteIndependent(email: String, phone: String, relationship: String, profileId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = familyRepository.inviteIndependentMember(email, phone, relationship, profileId)
            if (result.isSuccess) {
                _uiState.update { it.copy(userMessage = "Invitation sent successfully!") }
                onSuccess()
            } else {
                _uiState.update { it.copy(userMessage = result.exceptionOrNull()?.localizedMessage ?: "Failed to send invitation") }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
