package com.example.madicare.UI.familymemeber.addmeber

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// --- Data Models ---
data class MedicineStatus(
    val id: String,
    val time: String,
    val name: String,
    val subtitle: String,
    val isTaken: Boolean,
    val takenTime: String? = null
)

data class MedicineStock(
    val id: String,
    val name: String,
    val currentStock: Int,
    val totalStock: Int,
    val bottleCapColor: Color
)

data class MedicineUiState(
    val userName: String = "Ramesh Das",
    val date: String = "Today, 28 Oct 2026",
    val selectedTab: Int = 0, // 0 = Today, 1 = Week, 2 = Month
    val statuses: List<MedicineStatus> = emptyList(),
    val stocks: List<MedicineStock> = emptyList()
)

// --- ViewModel ---
class MedicineViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(MedicineUiState())
    val uiState: StateFlow<MedicineUiState> = _uiState.asStateFlow()

    init {
        loadMedicineData()
    }

    private fun loadMedicineData() {
        _uiState.update {
            it.copy(
                statuses = listOf(
                    MedicineStatus("1", "8:00 AM", "Paracetamol", "Daily", true, "8:05 AM"),
                    MedicineStatus("2", "2:00 PM", "Vitamin D3", "", false),
                    MedicineStatus("3", "8:00 PM", "BP Medicine", "", false)
                ),
                stocks = listOf(
                    MedicineStock("1", "Paracetamol", 20, 30, Color(0xFF4DB6AC)),
                    MedicineStock("2", "Vitamin D3", 15, 30, Color(0xFFFFB74D)),
                    MedicineStock("3", "BP Medicine", 8, 30, Color(0xFFE57373))
                )
            )
        }
    }

    // Example function to change tabs
    fun onTabSelected(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }
}