package com.example.madicare.UI.familymemeber.addmeber.family



import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ==========================================
// MODELS
// ==========================================
data class FamilyMember(
    val id: String,
    val name: String,
    val relation: String,          // "You - Patient", "Family Member"
    val sharingOn: Boolean = false, // patient: shares data
    val notificationsOn: Boolean = false, // family: receives alerts
    val avatarRes: Int? = null     // optional drawable, else initials are shown
)

enum class DoseStatus { TAKEN, WAITING, MISSED }

data class MemberDose(
    val name: String,
    val frequency: String,
    val time: String,
    val status: DoseStatus
)

data class MedicineStock(
    val name: String,
    val left: Int,
    val total: Int
) {
    val percent: Int get() = if (total == 0) 0 else (left * 100) / total
}

data class MemberStatusUiState(
    val member: FamilyMember,
    val dateText: String,
    val doses: List<MemberDose>,
    val stocks: List<MedicineStock>
)

// ==========================================
// VIEWMODEL
// ==========================================
class FamilyViewModel : ViewModel() {

    // State for the Family Care screen
    private val _members = MutableStateFlow<List<FamilyMember>>(emptyList())
    val members: StateFlow<List<FamilyMember>> = _members.asStateFlow()

    // State for the Member Status screen
    private val _memberStatus = MutableStateFlow<MemberStatusUiState?>(null)
    val memberStatus: StateFlow<MemberStatusUiState?> = _memberStatus.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        // Simulating data loading from a repository or database
        _members.value = listOf(
            FamilyMember("1", "Ramesh Das", "You - Patient", sharingOn = true),
            FamilyMember("2", "Maa", "Family Member", notificationsOn = true)
        )

        // Pre-loading status for demonstration (usually triggered by onMemberClick)
        _memberStatus.value = MemberStatusUiState(
            member = _members.value.first(),
            dateText = "Today, 28 Oct 2026",
            doses = listOf(
                MemberDose("Paracetamol", "Daily", "8:00 AM", DoseStatus.TAKEN),
                MemberDose("Vitamin D3", "Daily", "2:00 PM", DoseStatus.WAITING),
                MemberDose("BP Medicine", "Daily", "8:00 PM", DoseStatus.WAITING)
            ),
            stocks = listOf(
                MedicineStock("Paracetamol", 20, 30),
                MedicineStock("Vitamin D3", 15, 30),
                MedicineStock("BP Medicine", 8, 30)
            )
        )
    }

    // Example UI Action
    fun onMemberSelected(memberId: String) {
        // In a real app, you would fetch the specific status for this member
        val selectedMember = _members.value.find { it.id == memberId } ?: return
        // _memberStatus.value = repository.getStatusFor(selectedMember)
    }
}