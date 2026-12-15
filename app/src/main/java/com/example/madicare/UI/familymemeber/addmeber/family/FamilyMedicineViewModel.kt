package com.example.madicare.UI.familymemeber.addmeber.family

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.DATABASE.DoseLogEntity
import com.example.madicare.DATABASE.ProfileEntity
import com.example.madicare.DATABASE.medicine_details
import com.example.madicare.domain.repository.FamilyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FamilyMedicineUiState(
    val profile: ProfileEntity? = null,
    val medicines: List<medicine_details> = emptyList(),
    val doseLogs: List<DoseLogEntity> = emptyList(),
    val adherencePercentage: Int = 100,
    val takenCount: Int = 0,
    val pendingCount: Int = 0,
    val missedCount: Int = 0,
    val lastSyncTime: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val showPermissionsDialog: Boolean = false
)

@HiltViewModel
class FamilyMedicineViewModel @Inject constructor(
    private val familyRepository: FamilyRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val profileId: Long = savedStateHandle.get<Long>("profileId") ?: 1L

    private val _uiState = MutableStateFlow(FamilyMedicineUiState())
    val uiState: StateFlow<FamilyMedicineUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            familyRepository.getFamilyProfiles().collectLatest { profiles ->
                val profile = profiles.find { it.id == profileId }
                _uiState.update { it.copy(profile = profile) }
            }
        }

        viewModelScope.launch {
            familyRepository.getMedicinesForProfile(profileId).collectLatest { meds ->
                _uiState.update { it.copy(medicines = meds) }
                calculateAdherence()
            }
        }

        viewModelScope.launch {
            familyRepository.getDoseLogsForProfile(profileId).collectLatest { logs ->
                _uiState.update { it.copy(doseLogs = logs) }
                calculateAdherence()
            }
        }
    }

    private fun calculateAdherence() {
        val meds = _uiState.value.medicines
        val logs = _uiState.value.doseLogs
        val taken = logs.count { it.status == "TAKEN" }
        val missed = logs.count { it.status == "MISSED" }
        val pending = meds.size - (taken + missed).coerceAtLeast(0)
        val total = (taken + missed + pending).coerceAtLeast(1)
        val percentage = ((taken.toFloat() / total.toFloat()) * 100).toInt().coerceIn(0, 100)

        _uiState.update {
            it.copy(
                takenCount = taken,
                missedCount = missed,
                pendingCount = pending.coerceAtLeast(0),
                adherencePercentage = percentage,
                isLoading = false
            )
        }
    }

    fun markDose(medicineId: Long, doseLogId: String, status: String) {
        viewModelScope.launch {
            val result = familyRepository.markDoseStatus(profileId, medicineId, doseLogId, status, "Caregiver")
            if (result.isSuccess) {
                _uiState.update { it.copy(userMessage = "Dose marked as $status") }
            } else {
                _uiState.update { it.copy(userMessage = result.exceptionOrNull()?.localizedMessage ?: "Action denied or failed") }
            }
        }
    }

    fun updatePermissions(uid: String, viewMeds: Boolean, viewHist: Boolean, alerts: Boolean, manageMeds: Boolean, editProf: Boolean) {
        viewModelScope.launch {
            val result = familyRepository.updatePermissions(profileId, uid, viewMeds, viewHist, alerts, manageMeds, editProf)
            if (result.isSuccess) {
                _uiState.update { it.copy(userMessage = "Permissions updated successfully", showPermissionsDialog = false) }
            } else {
                _uiState.update { it.copy(userMessage = "Failed to update permissions") }
            }
        }
    }

    fun setPermissionsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showPermissionsDialog = visible) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
