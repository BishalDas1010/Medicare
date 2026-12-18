package com.example.madicare.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.madicare.DATABASE.HealthRecordEntity
import com.example.madicare.DATABASE.MedicareDao
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

/* =============================================================================
 * 1. MODELS
 * ========================================================================== */

enum class HealthCategory(val key: String, val title: String, val unitLabel: String) {
    WATER("water", "Water", "ml"),
    HEART_RATE("heart_rate", "Heart Rate", "bpm"),
    BLOOD_PRESSURE("blood_pressure", "Blood Pressure", "mmHg"),
    SLEEP("sleep", "Sleep", "h"),
    WEIGHT("weight", "Weight", "kg"),
    GLUCOSE("glucose", "Glucose", "mg/dL"),
    TEMPERATURE("temperature", "Body Temperature", "°C"),
    SPO2("spo2", "SpO2", "%");

    val allowsDecimal: Boolean get() = this == WEIGHT || this == TEMPERATURE

    companion object {
        fun fromKey(key: String?): HealthCategory? = values().firstOrNull { it.key == key }
    }
}

enum class TimeRange(val label: String) { DAY("Day"), WEEK("Week"), MONTH("Month") }

/** Sleep and weight don't make sense as a "daily" view. */
val HealthCategory.availableRanges: List<TimeRange>
    get() = when (this) {
        HealthCategory.SLEEP, HealthCategory.WEIGHT -> listOf(TimeRange.WEEK, TimeRange.MONTH)
        else -> TimeRange.values().toList()
    }

enum class TempUnit(val symbol: String) {
    C("°C"), F("°F");

    fun fromCelsius(c: Double): Double = if (this == C) c else c * 9.0 / 5.0 + 32.0
    fun toCelsius(v: Double): Double = if (this == C) v else (v - 32.0) * 5.0 / 9.0
    fun format(celsius: Double): String = "${formatNumber(fromCelsius(celsius), 1)} $symbol"
}

enum class GlucoseType(val label: String) {
    FASTING("Fasting"), BEFORE_MEAL("Before meal"), AFTER_MEAL("After meal"),
    BEDTIME("Bedtime"), RANDOM("Random")
}

/**
 * One Firestore document = one reading. A single generic model keeps the repository tiny.
 *
 * Storage conventions (always the same, whatever the user sees on screen):
 *  - timestamp : epoch millis (UTC instant)
 *  - WATER     : value = ml
 *  - HEART_RATE: value = bpm
 *  - BP        : value = systolic, value2 = diastolic, value3 = pulse (optional), unit = mmHg
 *  - SLEEP     : value = duration in MINUTES, sleepStart/sleepEnd = epoch millis, timestamp = wake time
 *  - WEIGHT    : value = kg
 *  - GLUCOSE   : value = mg/dL, label = measurement type
 *  - TEMP      : value = always °C (converted for display)
 *  - SPO2      : value = %
 */
data class HealthRecord(
    val id: String = "",
    val memberId: String = "",
    val category: String = "",
    val timestamp: Long = 0L,
    val value: Double = 0.0,
    val value2: Double? = null,
    val value3: Double? = null,
    val unit: String = "",
    val label: String? = null,
    val sleepStart: Long? = null,
    val sleepEnd: Long? = null,
    /** "manual" for typed entries. Use e.g. "device:<name>" only for verified connected sources. */
    val source: String = "manual",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

/* =============================================================================
 * 2. REPOSITORY  (Firestore)
 * ========================================================================== */

interface HealthRepository {
    fun observeRecords(memberId: String): Flow<List<HealthRecord>>
    suspend fun save(memberId: String, record: HealthRecord)
    suspend fun delete(memberId: String, recordId: String)
}

/**
 * Path:  users/{ownerUid}/members/{memberId}/health_records/{recordId}
 *
 * !! Adjust [collection] ONLY, to match your existing family-member structure.
 * [ownerUid] should return the signed-in account uid (same one your other repositories use).
 */
class FirestoreHealthRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val ownerUid: () -> String?
) : HealthRepository {

    private fun collection(memberId: String) = ownerUid()?.let { uid ->
        db.collection("users").document(uid)
            .collection("members").document(memberId)
            .collection("health_records")
    }

    override fun observeRecords(memberId: String): Flow<List<HealthRecord>> {
        val col = collection(memberId) ?: return flowOf(emptyList())
        return callbackFlow {
            val reg = col.orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1000)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        close(err)
                        return@addSnapshotListener
                    }
                    val list = snap?.documents?.mapNotNull { d ->
                        d.toObject(HealthRecord::class.java)?.copy(id = d.id)
                    }.orEmpty()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }
    }

    override suspend fun save(memberId: String, record: HealthRecord) {
        val col = collection(memberId) ?: error("Not signed in")
        val id = record.id.ifBlank { UUID.randomUUID().toString() }
        col.document(id).set(record.copy(id = id, memberId = memberId)).await()
    }

    override suspend fun delete(memberId: String, recordId: String) {
        val col = collection(memberId) ?: error("Not signed in")
        col.document(recordId).delete().await()
    }
}

/* =============================================================================
 * 3. UI STATE
 * ========================================================================== */

data class HealthUiState(
    val isLoading: Boolean = true,
    val memberId: String? = null,
    /** All records of the active member, newest first. */
    val records: List<HealthRecord> = emptyList(),
    val range: TimeRange = TimeRange.WEEK,
    val tempUnit: TempUnit = TempUnit.C,
    val error: String? = null
)

data class RecordFormState(
    val category: HealthCategory,
    val editingId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    /** WATER ml, HR bpm, BP systolic, WEIGHT kg, GLUCOSE mg/dL, TEMP value, SPO2 % */
    val primary: String = "",
    /** BP diastolic */
    val secondary: String = "",
    /** BP pulse (optional) */
    val tertiary: String = "",
    val glucoseType: GlucoseType = GlucoseType.RANDOM,
    val tempUnit: TempUnit = TempUnit.C,
    val bedMinutes: Int = 22 * 60,
    val wakeMinutes: Int = 6 * 60,
    val primaryError: String? = null,
    val secondaryError: String? = null,
    val tertiaryError: String? = null,
    val generalError: String? = null,
    val isSaving: Boolean = false
) {
    val sleepDurationMinutes: Int get() = ((wakeMinutes - bedMinutes) + 1440) % 1440
    val hasErrors: Boolean
        get() = primaryError != null || secondaryError != null ||
                tertiaryError != null || generalError != null
}

/* =============================================================================
 * 4. CHART / FORMAT HELPERS  (pure functions, no Compose)
 * ========================================================================== */

data class ChartPoint(
    val time: Long,
    val y: Double,
    val y2: Double? = null,
    val label: String,
    val dateOnly: Boolean = false
)

data class ChartData(val points: List<ChartPoint>, val isBar: Boolean, val twoSeries: Boolean)

private const val MINUTE_MS = 60_000L

fun formatNumber(v: Double, decimals: Int = 0): String =
    if (decimals == 0 && v % 1.0 == 0.0) v.toLong().toString()
    else String.format(Locale.US, "%.${maxOf(decimals, 1)}f", v)

fun durationText(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "${m}m"
        m == 0 -> "${h}h"
        else -> "${h}h ${m}m"
    }
}

fun startOfDay(ts: Long, daysBack: Int = 0): Long =
    Calendar.getInstance().apply {
        timeInMillis = ts
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, -daysBack)
    }.timeInMillis

fun rangeStart(range: TimeRange, now: Long = System.currentTimeMillis()): Long = when (range) {
    TimeRange.DAY -> startOfDay(now)
    TimeRange.WEEK -> startOfDay(now, 6)
    TimeRange.MONTH -> startOfDay(now, 29)
}

private fun minutesOfDay(ts: Long): Int =
    Calendar.getInstance().apply { timeInMillis = ts }.let {
        it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
    }

private fun atMinutes(dateTs: Long, minutes: Int): Long =
    Calendar.getInstance().apply {
        timeInMillis = dateTs
        set(Calendar.HOUR_OF_DAY, minutes / 60); set(Calendar.MINUTE, minutes % 60)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

private fun clockText(ts: Long): String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ts))

fun HealthRecord.displayText(tempUnit: TempUnit): String = when (HealthCategory.fromKey(category)) {
    HealthCategory.WATER -> "${formatNumber(value)} ml"
    HealthCategory.HEART_RATE -> "${formatNumber(value)} bpm"
    HealthCategory.BLOOD_PRESSURE -> "${formatNumber(value)}/${formatNumber(value2 ?: 0.0)} mmHg"
    HealthCategory.SLEEP -> durationText(value.toInt())
    HealthCategory.WEIGHT -> "${formatNumber(value, 1)} kg"
    HealthCategory.GLUCOSE -> "${formatNumber(value)} mg/dL"
    HealthCategory.TEMPERATURE -> tempUnit.format(value)
    HealthCategory.SPO2 -> "${formatNumber(value)}%"
    null -> formatNumber(value)
}

/** Secondary line for history rows / latest card. */
fun HealthRecord.detailText(): String? = when (HealthCategory.fromKey(category)) {
    HealthCategory.BLOOD_PRESSURE -> value3?.let { "Pulse ${formatNumber(it)} bpm" }
    HealthCategory.GLUCOSE -> label
    HealthCategory.SLEEP ->
        if (sleepStart != null && sleepEnd != null) "${clockText(sleepStart)} – ${clockText(sleepEnd)}" else null
    else -> null
}

fun buildChartData(
    records: List<HealthRecord>,
    category: HealthCategory,
    range: TimeRange,
    tempUnit: TempUnit,
    now: Long = System.currentTimeMillis()
): ChartData {
    val start = rangeStart(range, now)
    val inRange = records
        .filter { it.category == category.key && it.timestamp >= start }
        .sortedBy { it.timestamp }

    val isBar = category == HealthCategory.WATER || category == HealthCategory.SLEEP

    val points: List<ChartPoint> = when {
        category == HealthCategory.WATER && range != TimeRange.DAY ->
            inRange.groupBy { startOfDay(it.timestamp) }
                .map { (day, list) ->
                    val sum = list.sumOf { it.value }
                    ChartPoint(day, sum, null, "${formatNumber(sum)} ml total", dateOnly = true)
                }
                .sortedBy { it.time }

        category == HealthCategory.SLEEP ->
            inRange.map {
                ChartPoint(it.timestamp, it.value / 60.0, null, durationText(it.value.toInt()), dateOnly = true)
            }

        category == HealthCategory.BLOOD_PRESSURE ->
            inRange.map { ChartPoint(it.timestamp, it.value, it.value2, it.displayText(tempUnit)) }

        category == HealthCategory.TEMPERATURE ->
            inRange.map { ChartPoint(it.timestamp, tempUnit.fromCelsius(it.value), null, tempUnit.format(it.value)) }

        else -> inRange.map { ChartPoint(it.timestamp, it.value, null, it.displayText(tempUnit)) }
    }
    return ChartData(points, isBar, twoSeries = category == HealthCategory.BLOOD_PRESSURE)
}

/** Last up-to-7 values used for the tiny trend preview on dashboard cards. */
fun sparkline(records: List<HealthRecord>, category: HealthCategory, tempUnit: TempUnit): List<Double> =
    buildChartData(records, category, TimeRange.MONTH, tempUnit).points.takeLast(7).map { it.y }

/* =============================================================================
 * 5. VIEWMODEL
 * ========================================================================== */

/**
 * Create ONE instance scoped to the Activity / nav graph and share it between the
 * dashboard and the detail screens.
 *
 * @param activeMemberId the family member whose records are shown (null = none selected).
 *        Records are loaded per member, and the list is cleared on every switch,
 *        so members' data never mix.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HealthViewModel(
    private val repository: HealthRepository,
    private val activeMemberId: StateFlow<String?>
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()

    private val _form = MutableStateFlow<RecordFormState?>(null)
    val form: StateFlow<RecordFormState?> = _form.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            activeMemberId
                .onEach { id ->
                    _form.value = null
                    _uiState.update { it.copy(memberId = id, records = emptyList(), isLoading = id != null) }
                }
                .flatMapLatest { id ->
                    if (id == null) flowOf(emptyList())
                    else repository.observeRecords(id).catch { e ->
                        _uiState.update { it.copy(error = e.message ?: "Couldn't load health records") }
                        emit(emptyList())
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(records = list.sortedByDescending { r -> r.timestamp }, isLoading = false) }
                }
        }
    }

    /* ---------- filters / preferences ---------- */

    fun setRange(range: TimeRange) = _uiState.update { it.copy(range = range) }
    fun clearError() = _uiState.update { it.copy(error = null) }

    /* ---------- form lifecycle ---------- */

    fun startAdd(category: HealthCategory) {
        _form.value = RecordFormState(category = category, tempUnit = _uiState.value.tempUnit)
    }

    fun startEdit(record: HealthRecord) {
        val category = HealthCategory.fromKey(record.category) ?: return
        val unit = _uiState.value.tempUnit
        var f = RecordFormState(
            category = category,
            editingId = record.id,
            timestamp = record.timestamp,
            tempUnit = unit
        )
        f = when (category) {
            HealthCategory.BLOOD_PRESSURE -> f.copy(
                primary = input(record.value),
                secondary = input(record.value2 ?: 0.0),
                tertiary = record.value3?.let { input(it) } ?: ""
            )
            HealthCategory.SLEEP -> f.copy(
                bedMinutes = minutesOfDay(record.sleepStart ?: (record.timestamp - record.value.toLong() * MINUTE_MS)),
                wakeMinutes = minutesOfDay(record.sleepEnd ?: record.timestamp)
            )
            HealthCategory.GLUCOSE -> f.copy(
                primary = input(record.value),
                glucoseType = GlucoseType.values().firstOrNull { it.label == record.label } ?: GlucoseType.RANDOM
            )
            HealthCategory.TEMPERATURE -> f.copy(primary = input(unit.fromCelsius(record.value), 1))
            else -> f.copy(primary = input(record.value, if (category == HealthCategory.WEIGHT) 1 else 0))
        }
        _form.value = f
    }

    fun dismissForm() { _form.value = null }

    private fun input(v: Double, decimals: Int = 0) =
        if (decimals == 0 && v % 1.0 == 0.0) v.toLong().toString()
        else String.format(Locale.US, "%.${maxOf(decimals, 1)}f", v).trimEnd('0').trimEnd('.')

    private inline fun updateForm(block: (RecordFormState) -> RecordFormState) =
        _form.update { it?.let(block) }

    private fun sanitize(raw: String, decimal: Boolean): String {
        if (!decimal) return raw.filter { it.isDigit() }.take(5)
        val s = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
        val firstDot = s.indexOf('.')
        val cleaned = if (firstDot < 0) s else s.substring(0, firstDot + 1) + s.substring(firstDot + 1).replace(".", "")
        return cleaned.take(7)
    }

    fun onPrimaryChange(v: String) = updateForm { it.copy(primary = sanitize(v, it.category.allowsDecimal), primaryError = null, generalError = null) }
    fun onSecondaryChange(v: String) = updateForm { it.copy(secondary = sanitize(v, false), secondaryError = null, generalError = null) }
    fun onTertiaryChange(v: String) = updateForm { it.copy(tertiary = sanitize(v, false), tertiaryError = null, generalError = null) }
    fun onTimestampChange(ts: Long) = updateForm { it.copy(timestamp = ts, generalError = null) }
    fun onBedChange(minutes: Int) = updateForm { it.copy(bedMinutes = minutes, generalError = null) }
    fun onWakeChange(minutes: Int) = updateForm { it.copy(wakeMinutes = minutes, generalError = null) }
    fun onGlucoseTypeChange(t: GlucoseType) = updateForm { it.copy(glucoseType = t) }

    fun onFormTempUnitChange(unit: TempUnit) {
        _uiState.update { it.copy(tempUnit = unit) }
        updateForm { f ->
            val converted = f.primary.toDoubleOrNull()?.let {
                input(unit.fromCelsius(f.tempUnit.toCelsius(it)), 1)
            } ?: f.primary
            f.copy(tempUnit = unit, primary = converted, primaryError = null)
        }
    }

    /* ---------- save / delete ---------- */

    fun save() {
        val current = _form.value ?: return
        if (current.isSaving) return
        val memberId = _uiState.value.memberId
        if (memberId == null) {
            _form.value = current.copy(generalError = "Select a family member first.")
            return
        }
        val validated = validate(current)
        if (validated.hasErrors) {
            _form.value = validated
            return
        }
        val now = System.currentTimeMillis()
        val existing = _uiState.value.records.firstOrNull { it.id == current.editingId }
        val record = validated.toRecord(memberId, existing, now)

        _form.value = validated.copy(isSaving = true)
        viewModelScope.launch {
            runCatching { repository.save(memberId, record) }
                .onSuccess {
                    _form.value = null
                    _messages.tryEmit(if (current.editingId == null) "Record saved" else "Record updated")
                }
                .onFailure {
                    _form.update { f -> f?.copy(isSaving = false, generalError = "Couldn't save. Check your connection and try again.") }
                }
        }
    }

    fun delete(record: HealthRecord) {
        val memberId = _uiState.value.memberId ?: return
        viewModelScope.launch {
            runCatching { repository.delete(memberId, record.id) }
                .onSuccess { _messages.tryEmit("Record deleted") }
                .onFailure { _messages.tryEmit("Couldn't delete the record") }
        }
    }

    /* ---------- validation ---------- */

    private fun validate(f: RecordFormState): RecordFormState {
        var s = f.copy(primaryError = null, secondaryError = null, tertiaryError = null, generalError = null)

        fun check(v: Double?, min: Double, max: Double, name: String, unit: String): String? = when {
            v == null -> "Enter $name"
            v < min || v > max -> "Enter $name between ${formatNumber(min)} and ${formatNumber(max)} $unit"
            else -> null
        }

        val p = f.primary.toDoubleOrNull()
        when (f.category) {
            HealthCategory.WATER -> s = s.copy(primaryError = check(p, 1.0, 5000.0, "an amount", "ml"))
            HealthCategory.HEART_RATE -> s = s.copy(primaryError = check(p, 20.0, 250.0, "a heart rate", "bpm"))
            HealthCategory.BLOOD_PRESSURE -> {
                val sys = p
                val dia = f.secondary.toDoubleOrNull()
                val pulse = f.tertiary.toDoubleOrNull()
                s = s.copy(
                    primaryError = check(sys, 50.0, 260.0, "systolic", "mmHg"),
                    secondaryError = check(dia, 30.0, 160.0, "diastolic", "mmHg")
                )
                if (s.primaryError == null && s.secondaryError == null && sys!! <= dia!!) {
                    s = s.copy(secondaryError = "Diastolic must be lower than systolic")
                }
                if (f.tertiary.isNotBlank()) s = s.copy(tertiaryError = check(pulse, 20.0, 250.0, "a pulse", "bpm"))
            }
            HealthCategory.SLEEP ->
                if (f.sleepDurationMinutes <= 0) s = s.copy(generalError = "Bedtime and wake-up time can't be the same.")
            HealthCategory.WEIGHT -> s = s.copy(primaryError = check(p, 2.0, 500.0, "a weight", "kg"))
            HealthCategory.GLUCOSE -> s = s.copy(primaryError = check(p, 20.0, 600.0, "a reading", "mg/dL"))
            HealthCategory.TEMPERATURE -> s = s.copy(
                primaryError = if (f.tempUnit == TempUnit.C) check(p, 30.0, 45.0, "a temperature", "°C")
                else check(p, 86.0, 113.0, "a temperature", "°F")
            )
            HealthCategory.SPO2 -> s = s.copy(primaryError = check(p, 50.0, 100.0, "a percentage", "%"))
        }
        if (s.generalError == null && f.timestamp > System.currentTimeMillis() + 5 * MINUTE_MS) {
            s = s.copy(generalError = "The date and time can't be in the future.")
        }
        return s
    }

    private fun RecordFormState.toRecord(memberId: String, existing: HealthRecord?, now: Long): HealthRecord {
        val base = HealthRecord(
            id = editingId ?: "",
            memberId = memberId,
            category = category.key,
            timestamp = timestamp,
            source = existing?.source ?: "manual",
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        return when (category) {
            HealthCategory.WATER, HealthCategory.HEART_RATE, HealthCategory.SPO2 ->
                base.copy(value = primary.toDouble(), unit = category.unitLabel)
            HealthCategory.WEIGHT ->
                base.copy(value = primary.toDouble(), unit = "kg")
            HealthCategory.BLOOD_PRESSURE ->
                base.copy(
                    value = primary.toDouble(),
                    value2 = secondary.toDouble(),
                    value3 = tertiary.toDoubleOrNull(),
                    unit = "mmHg"
                )
            HealthCategory.SLEEP -> {
                val end = atMinutes(timestamp, wakeMinutes)
                val duration = sleepDurationMinutes
                base.copy(
                    timestamp = end,
                    value = duration.toDouble(),
                    unit = "min",
                    sleepStart = end - duration * MINUTE_MS,
                    sleepEnd = end
                )
            }
            HealthCategory.GLUCOSE ->
                base.copy(value = primary.toDouble(), unit = "mg/dL", label = glucoseType.label)
            HealthCategory.TEMPERATURE -> {
                val celsius = tempUnit.toCelsius(primary.toDouble())
                base.copy(value = Math.round(celsius * 10.0) / 10.0, unit = "°C")
            }
        }
    }
}

class HealthViewModelFactory(
    private val repository: HealthRepository,
    private val activeMemberId: StateFlow<String?>
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        HealthViewModel(repository, activeMemberId) as T
}

class RoomHealthRepository(
    private val dao: com.example.madicare.DATABASE.MedicareDao
) : HealthRepository {
    override fun observeRecords(memberId: String): Flow<List<HealthRecord>> {
        return dao.getHealthRecordsForMember(memberId).map { entities ->
            entities.map { entity ->
                HealthRecord(
                    id = entity.id,
                    memberId = entity.memberId,
                    category = entity.category,
                    timestamp = entity.timestamp,
                    value = entity.value,
                    value2 = entity.value2,
                    value3 = entity.value3,
                    unit = entity.unit,
                    label = entity.label,
                    sleepStart = entity.sleepStart,
                    sleepEnd = entity.sleepEnd,
                    source = entity.source,
                    createdAt = entity.createdAt,
                    updatedAt = entity.updatedAt
                )
            }
        }
    }

    override suspend fun save(memberId: String, record: HealthRecord) {
        val entity = com.example.madicare.DATABASE.HealthRecordEntity(
            id = record.id.ifBlank { UUID.randomUUID().toString() },
            memberId = memberId,
            category = record.category,
            timestamp = record.timestamp,
            value = record.value,
            value2 = record.value2,
            value3 = record.value3,
            unit = record.unit,
            label = record.label,
            sleepStart = record.sleepStart,
            sleepEnd = record.sleepEnd,
            source = record.source,
            createdAt = if (record.createdAt == 0L) System.currentTimeMillis() else record.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        dao.insertHealthRecord(entity)
    }

    override suspend fun delete(memberId: String, recordId: String) {
        dao.deleteHealthRecord(recordId)
    }
}

/* =============================================================================
 * 6. FIRESTORE SECURITY RULES  (paste into firestore.rules; adjust the path if you changed it)
 * =============================================================================
 *
 * match /users/{uid}/members/{memberId}/health_records/{recordId} {
 *   function signedInOwner() { return request.auth != null && request.auth.uid == uid; }
 *   function validRecord() {
 *     let d = request.resource.data;
 *     return d.memberId == memberId
 *       && d.category in ['water','heart_rate','blood_pressure','sleep','weight','glucose','temperature','spo2']
 *       && d.value is number
 *       && d.timestamp is int
 *       && d.timestamp <= request.time.toMillis() + 300000
 *       && d.keys().hasOnly(['id','memberId','category','timestamp','value','value2','value3',
 *                            'unit','label','sleepStart','sleepEnd','source','createdAt','updatedAt']);
 *   }
 *   allow read:   if signedInOwner();
 *   allow create: if signedInOwner() && validRecord();
 *   allow update: if signedInOwner() && validRecord() && resource.data.memberId == memberId;
 *   allow delete: if signedInOwner();
 * }
 *
 * If a linked caregiver should also read a patient's records, add a separate `allow read` that
 * checks your existing ACCEPTED link document (same pattern you already use for medicine reports),
 * and keep write access owner-only.
 *
 * Gradle: kotlinx-coroutines-play-services (for .await()), firebase-firestore, lifecycle-viewmodel.
 */