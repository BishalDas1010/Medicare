package com.example.madicare.UI.report

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

// ---------- Models ----------
enum class ReportPeriod(val label: String) { WEEK("Week"), MONTH("Month"), YEAR("Year") }
enum class DayStatus { FULL, PARTIAL, MISSED, NONE }
data class RecentDay(val label: String, val status: DayStatus)

data class MedicineAdherence(
    val name: String, val taken: Int, val total: Int,
    val dosage: String = "", val schedule: String = "",
    val pillsLeft: Int = -1, val daysLeft: Int = -1,
    val recent: List<Boolean> = emptyList(), val note: String = ""
) {
    val percent: Int get() = if (total == 0) 0 else (taken * 100f / total).roundToInt()
}

data class TimeSlot(val label: String, val time: String, val taken: Int, val total: Int) {
    val percent: Int get() = if (total == 0) 0 else (taken * 100f / total).roundToInt()
}

data class Achievement(val title: String, val detail: String, val unlocked: Boolean)

data class ReportData(
    val adherence: Int, val trend: Int, val compareLabel: String, val periodLabel: String,
    val labels: List<String>, val points: List<Float>,
    val taken: Int, val missed: Int, val streak: Int, val bestStreak: Int,
    val medicines: List<MedicineAdherence>, val insight: String,
    val rangeLabel: String = "", val goal: Int = 90,
    val onTime: Int = taken, val late: Int = 0,
    val timeSlots: List<TimeSlot> = emptyList(),
    val recentDays: List<RecentDay> = emptyList(),
    val tips: List<String> = emptyList(),
    val achievements: List<Achievement> = emptyList()
)

// ---------- Sample data ----------
fun sampleReportData(period: ReportPeriod): ReportData {
    val days = listOf("Thu", "Fri", "Sat", "Sun", "Mon", "Tue", "Wed").mapIndexed { i, d ->
        RecentDay(d, if (i == 0) DayStatus.PARTIAL else DayStatus.FULL)
    }
    val scale = when (period) { ReportPeriod.WEEK -> 1; ReportPeriod.MONTH -> 4; ReportPeriod.YEAR -> 48 }
    return ReportData(
        adherence = 84, trend = 6, compareLabel = "last ${period.label.lowercase()}",
        periodLabel = "This ${period.label.lowercase()}",
        labels = emptyList(), points = emptyList(),
        taken = 32 * scale, missed = 6 * scale, streak = 6, bestStreak = 12,
        medicines = listOf(
            MedicineAdherence("Metformin 500mg", 13 * scale, 14 * scale),
            MedicineAdherence("Amlodipine 5mg", 11 * scale, 12 * scale),
            MedicineAdherence("Vitamin D3", 8 * scale, 12 * scale)
        ),
        insight = "Vitamin D3 is the dose that slips most often. Pair it with lunch.",
        timeSlots = listOf(
            TimeSlot("Morning", "8:00 AM", 13 * scale, 14 * scale),
            TimeSlot("Night", "9:30 PM", 6 * scale, 8 * scale)
        ),
        recentDays = days
    )
}

// ---------- Colors ----------
private val Bg = Color(0xFFF5F8F5)
private val Green = Color(0xFF1F6B53)
private val Amber = Color(0xFFF4B860)
private val Coral = Color(0xFFF2A196)
private val Mint = Color(0xFFE6F0EA)
private val Ink = Color(0xFF1B332B)
private val Soft = Color(0xFF5F746B)

// ---------- Screen ----------
@Composable
fun HealthReportScreen(
    onBackClick: (() -> Unit)? = null,
    onDownloadClick: () -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val data by viewModel.reportData.collectAsStateWithLifecycle()
    val period by viewModel.selectedPeriod.collectAsStateWithLifecycle()
    HealthReportScreenContent(onBackClick, onDownloadClick, period, data) { viewModel.selectPeriod(it) }
}

@Composable
fun HealthReportScreenContent(
    onBackClick: (() -> Unit)? = null,
    onDownloadClick: () -> Unit = {},
    period: ReportPeriod = ReportPeriod.WEEK,
    data: ReportData = sampleReportData(period),
    onPeriodSelected: (ReportPeriod) -> Unit = {}
) {
    var showDetails by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Progress", Modifier.weight(1f), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
            FilledIconButton(
                onClick = onDownloadClick,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = Ink)
            ) { Icon(Icons.Filled.Share, "Download report") }
        }

        StreakCard(data)
        CalendarCard(data.recentDays, showDetails) { showDetails = !showDetails }

        if (showDetails) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportPeriod.entries.forEach {
                    FilterChip(
                        selected = it == period,
                        onClick = { onPeriodSelected(it) },
                        label = { Text(it.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Green, selectedLabelColor = Color.White
                        )
                    )
                }
            }
            WhiteCard {
                Title("${data.taken} taken, ${data.missed} missed")
                Text(data.insight, fontSize = 14.sp, color = Soft)
            }
            WhiteCard {
                Title("By medicine")
                data.medicines.forEach { ProgressLine(it.name, "${it.taken} of ${it.total}", it.percent) }
            }
            if (data.timeSlots.isNotEmpty()) {
                WhiteCard {
                    Title("By time of day")
                    data.timeSlots.forEach { ProgressLine("${it.label}, ${it.time}", "${it.taken} of ${it.total}", it.percent) }
                }
            }
        }
    }
}

// ---------- Components ----------
@Composable
private fun WhiteCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun Title(text: String) = Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)

@Composable
private fun StreakCard(data: ReportData) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Green).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Adherence streak", fontSize = 18.sp, color = Color.White)
                Text(
                    "${data.streak} ${if (data.streak == 1) "day" else "days"}",
                    fontSize = 44.sp, fontWeight = FontWeight.Bold, color = Color.White
                )
            }
            Box(Modifier.size(84.dp), Alignment.Center) {
                CircularProgressIndicator(
                    progress = { data.adherence / 100f },
                    modifier = Modifier.fillMaxSize(),
                    color = Amber,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    strokeWidth = 8.dp
                )
                Text("${data.adherence}%", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Text(
            if (data.adherence >= data.goal) "You reached your ${data.goal}% goal. Keep it going!"
            else "Reach your ${data.goal}% goal. ${data.goal - data.adherence} points to go.",
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.15f)).padding(14.dp),
            fontSize = 14.sp, color = Color.White
        )
    }
}

@Composable
private fun CalendarCard(recent: List<RecentDay>, expanded: Boolean, onToggle: () -> Unit) {
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    val month = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, monthOffset)
    }
    // The last item in recentDays is treated as today
    val history = recent.asReversed().mapIndexed { daysAgo, day ->
        val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
        date.get(Calendar.YEAR) * 1000 + date.get(Calendar.DAY_OF_YEAR) to day.status
    }.toMap()
    val blanks = (month.get(Calendar.DAY_OF_WEEK) + 5) % 7   // Monday first
    val length = month.getActualMaximum(Calendar.DAY_OF_MONTH)
    val cells = List(blanks) { 0 } + (1..length).toList()

    WhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Title(SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(month.time))
                Text("Monthly adherence", fontSize = 14.sp, color = Soft)
            }
            IconButton(onClick = { monthOffset-- }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month")
            }
            IconButton(onClick = { monthOffset++ }, enabled = monthOffset < 0) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month")
            }
        }
        HorizontalDivider(color = Mint)
        Row {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp, color = Soft)
            }
        }
        cells.chunked(7).forEach { week ->
            Row {
                repeat(7) { i ->
                    val day = week.getOrElse(i) { 0 }
                    Box(Modifier.weight(1f).height(36.dp), Alignment.Center) {
                        if (day > 0) {
                            val key = month.get(Calendar.YEAR) * 1000 + month.get(Calendar.DAY_OF_YEAR) + day - 1
                            val status = history[key]
                            val fill = when (status) {
                                DayStatus.FULL -> Green
                                DayStatus.PARTIAL -> Amber
                                DayStatus.MISSED -> Coral
                                else -> Color.Transparent
                            }
                            Box(Modifier.size(34.dp).clip(CircleShape).background(fill), Alignment.Center) {
                                Text("$day", fontSize = 14.sp, color = if (status == DayStatus.FULL) Color.White else Ink)
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.End)) {
            listOf("All taken" to Green, "Some" to Amber, "None" to Coral).forEach { (label, color) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                    Text(" $label", fontSize = 12.sp, color = Soft)
                }
            }
        }
        HorizontalDivider(color = Mint)
        TextButton(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
            Text(if (expanded) "Hide details" else "View details", color = Green, fontSize = 16.sp)
        }
    }
}

@Composable
private fun ProgressLine(label: String, count: String, percent: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row {
            Text(label, Modifier.weight(1f), fontSize = 14.sp, color = Ink)
            Text("$count, $percent%", fontSize = 14.sp, color = Soft)
        }
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = Green,
            trackColor = Mint
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HealthReportScreenPreview() {
    HealthReportScreenContent()
}