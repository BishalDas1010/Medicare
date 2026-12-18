package com.example.madicare.UI.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madicare.DATABASE.MedicareRepository
import com.example.madicare.DATABASE.medicine_details
import com.example.madicare.Data.DayModel
import com.example.madicare.Data.HomeUiState
import com.example.madicare.Data.Medicine
import com.example.madicare.Ennum.MedicineStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MedicareRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var selectedDate: Date = Date()
    private var allDbMedicines: List<medicine_details> = emptyList()
    private var allDoseLogs: List<com.example.madicare.DATABASE.DoseLogEntity> = emptyList()

    init {
        loadHomeData()
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(15000L)
                updateUiState()
            }
        }
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            launch {
                repository.userProfile.collect { profile ->
                    if (profile != null) {
                        _uiState.update {
                            it.copy(
                                profilePhotoRes = profile.profile_photo ?: com.example.madicare.R.drawable.user,
                                profilePhotoUrl = profile.profilePhotoUrl,
                                profileName = "${profile.person_Frist_nameval} ${profile.person_Last_name}".trim().ifBlank { "Bishal Das" }
                            )
                        }
                    }
                }
            }
            launch {
                repository.medicines.collect { dbMedicines ->
                    allDbMedicines = dbMedicines
                    updateUiState()
                }
            }
            launch {
                repository.getDoseLogsForProfile().collect { logs ->
                    allDoseLogs = logs
                    updateUiState()
                }
            }
        }
    }

    fun selectDate(date: Date) {
        selectedDate = date
        updateUiState()
    }

    private fun isDateInRange(selectedDate: Date, startDateStr: String, endDateStr: String): Boolean {
        val formats = listOf(
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()),
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
            SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()),
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        )

        val selectedCal = Calendar.getInstance().apply {
            time = selectedDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (startDateStr.isNotBlank()) {
            var startDate: Date? = null
            for (fmt in formats) {
                try {
                    startDate = fmt.parse(startDateStr.trim())
                    if (startDate != null) break
                } catch (_: Exception) {}
            }
            if (startDate != null) {
                val startCal = Calendar.getInstance().apply {
                    time = startDate
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (selectedCal.before(startCal)) {
                    return false
                }
            }
        }

        if (endDateStr.isNotBlank()) {
            var endDate: Date? = null
            for (fmt in formats) {
                try {
                    endDate = fmt.parse(endDateStr.trim())
                    if (endDate != null) break
                } catch (_: Exception) {}
            }
            if (endDate != null) {
                val endCal = Calendar.getInstance().apply {
                    time = endDate
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }
                if (selectedCal.after(endCal)) {
                    return false
                }
            }
        }

        return true
    }

    private fun updateUiState() {
        val dateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
        val dateStr = dateFormat.format(selectedDate)

        val calendarSelected = Calendar.getInstance().apply { time = selectedDate }
        val calendarToday = Calendar.getInstance()
        val isToday = calendarSelected.get(Calendar.YEAR) == calendarToday.get(Calendar.YEAR) &&
                calendarSelected.get(Calendar.DAY_OF_YEAR) == calendarToday.get(Calendar.DAY_OF_YEAR)

        val weekDays = generateWeekDays(selectedDate)

        val dayAbbrFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val selectedDayAbbr = dayAbbrFormat.format(selectedDate)

        val filteredMedicines = allDbMedicines.filter { item ->
            // Check start and end date range
            if (!isDateInRange(selectedDate, item.startDate, item.endDate)) {
                return@filter false
            }

            // Check frequency / day of week
            val howOften = item.howOften
            val selectedDays = item.selectedDays
            when {
                howOften.contains("Every day", ignoreCase = true) || howOften.isBlank() -> true
                selectedDays.isBlank() -> true
                else -> {
                    val daysList = selectedDays.split(",").map { it.trim() }
                    daysList.any { it.equals(selectedDayAbbr, ignoreCase = true) }
                }
            }
        }

        val mappedSchedule = mutableListOf<Medicine>()
        filteredMedicines.forEach { item ->
            val timesList = if (item.doseTimesJson.isNotBlank()) {
                item.doseTimesJson.split(",").map { it.trim() }.filter { it.isNotBlank() }
            } else {
                listOf(item.time.ifBlank { "8:00 AM" })
            }

            timesList.forEach { timeStr ->
                val status = resolveDoseStatus(item, timeStr, selectedDate, allDoseLogs)
                val bottleRes = if (item.bottleColorIndex != 0) item.bottleColorIndex else com.example.madicare.R.drawable.bluebotttle
                mappedSchedule.add(
                    Medicine(
                        id = "${item.mediId}_$timeStr",
                        name = item.medicineName ?: "Medicine",
                        dosage = "${item.dosePerTime} • ${item.howOften}",
                        time = timeStr,
                        status = status,
                        bottleDrawable = bottleRes,
                        medicineId = item.mediId
                    )
                )
            }
        }

        val sortedSchedule = mappedSchedule.sortedBy { med ->
            parseScheduledCalendar(med.time, selectedDate)?.timeInMillis ?: 0L
        }

        val takenCount = sortedSchedule.count { it.status == MedicineStatus.TAKEN }
        val totalCount = sortedSchedule.size

        val nextMedicineTime = sortedSchedule.firstOrNull { it.status == MedicineStatus.NEXT || it.status == MedicineStatus.UPCOMING }?.time
            ?: if (sortedSchedule.isNotEmpty()) "All Taken" else "None"

        _uiState.update {
            it.copy(
                dateString = dateStr,
                isToday = isToday,
                medicinesTaken = takenCount,
                totalMedicines = totalCount,
                nextTime = nextMedicineTime,
                schedule = sortedSchedule,
                weekDays = weekDays,
                isLoading = false
            )
        }
    }

    private fun resolveDoseStatus(
        item: medicine_details,
        timeStr: String,
        selectedDate: Date,
        doseLogs: List<com.example.madicare.DATABASE.DoseLogEntity>
    ): MedicineStatus {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = dateFormat.format(selectedDate)

        val matchingLog = doseLogs.find {
            it.medicineId == item.mediId && it.dateString == dateStr && it.scheduledTime.equals(timeStr.trim(), ignoreCase = true)
        }

        if (matchingLog?.status.equals("TAKEN", ignoreCase = true)) {
            return MedicineStatus.TAKEN
        }

        val selectedCal = Calendar.getInstance().apply {
            time = selectedDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val comparison = selectedCal.compareTo(todayCal)

        if (comparison > 0) {
            return MedicineStatus.UPCOMING
        } else if (comparison < 0) {
            return MedicineStatus.MISSED
        } else {
            val scheduledCal = parseScheduledCalendar(timeStr, selectedDate) ?: return MedicineStatus.UPCOMING
            val now = Calendar.getInstance()
            return if (now.before(scheduledCal)) {
                MedicineStatus.UPCOMING
            } else {
                MedicineStatus.NEXT
            }
        }
    }

    private fun parseScheduledCalendar(timeStr: String, baseDate: Date): Calendar? {
        return try {
            val format = SimpleDateFormat("h:mm a", Locale.getDefault())
            val parsedTime = format.parse(timeStr.trim()) ?: return null
            val timeCal = Calendar.getInstance().apply { time = parsedTime }

            Calendar.getInstance().apply {
                time = baseDate
                set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun generateWeekDays(selected: Date): List<DayModel> {
        val calendar = Calendar.getInstance().apply { time = selected }
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        val days = mutableListOf<DayModel>()
        val dateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
        val dayNameFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val dayNumFormat = SimpleDateFormat("d", Locale.getDefault())

        val selectedCal = Calendar.getInstance().apply { time = selected }

        for (i in 0..6) {
            val currentDate = calendar.time
            val dayName = dayNameFormat.format(currentDate)
            val dayNum = dayNumFormat.format(currentDate)
            val fullDateStr = dateFormat.format(currentDate)

            val isSelected = calendar.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
                    calendar.get(Calendar.DAY_OF_YEAR) == selectedCal.get(Calendar.DAY_OF_YEAR)

            days.add(DayModel(dayName, dayNum, fullDateStr, currentDate, isSelected))
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        return days
    }

    fun markAsTaken(medicineIdStr: String) {
        val parts = medicineIdStr.split("_", limit = 2)
        val medicineId = parts.firstOrNull()?.toLongOrNull() ?: 1L
        val timeStr = parts.getOrNull(1) ?: "8:00 AM"

        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = dateFormat.format(selectedDate)

        viewModelScope.launch {
            repository.markDoseTaken(medicineId, dateString, timeStr)
            updateUiState()
        }
    }
}
