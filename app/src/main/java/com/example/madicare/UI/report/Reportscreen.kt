package com.example.madicare.UI.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

// ==========================================
// MODELS (unchanged, your ViewModel keeps compiling)
// ==========================================
enum class ReportPeriod(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year")
}

private enum class DownloadState { IDLE, LOADING, DONE }

enum class DayStatus { FULL, PARTIAL, MISSED, NONE }

data class RecentDay(val label: String, val status: DayStatus)

data class MedicineAdherence(
    val name: String,
    val taken: Int,
    val total: Int,
    val dosage: String = "",
    val schedule: String = "",
    val pillsLeft: Int = -1,
    val daysLeft: Int = -1,
    val recent: List<Boolean> = emptyList(),
    val note: String = ""
) {
    val percent: Int get() = if (total == 0) 0 else (taken * 100f / total).roundToInt()
}

data class TimeSlot(val label: String, val time: String, val taken: Int, val total: Int) {
    val percent: Int get() = if (total == 0) 0 else (taken * 100f / total).roundToInt()
}

data class Achievement(val title: String, val detail: String, val unlocked: Boolean)

data class ReportData(
    val adherence: Int,
    val trend: Int,
    val compareLabel: String,
    val periodLabel: String,
    val labels: List<String>,
    val points: List<Float>,
    val taken: Int,
    val missed: Int,
    val streak: Int,
    val bestStreak: Int,
    val medicines: List<MedicineAdherence>,
    val insight: String,
    val rangeLabel: String = "",
    val goal: Int = 90,
    val onTime: Int = taken,
    val late: Int = 0,
    val timeSlots: List<TimeSlot> = emptyList(),
    val recentDays: List<RecentDay> = emptyList(),
    val tips: List<String> = emptyList(),
    val achievements: List<Achievement> = emptyList()
)

// ---- sample data (unchanged) ----
private val sampleRecentDays = listOf(
    RecentDay("Thu", DayStatus.PARTIAL), RecentDay("Fri", DayStatus.FULL),
    RecentDay("Sat", DayStatus.FULL), RecentDay("Sun", DayStatus.FULL),
    RecentDay("Mon", DayStatus.FULL), RecentDay("Tue", DayStatus.FULL),
    RecentDay("Wed", DayStatus.FULL)
)

private val sampleAchievements = listOf(
    Achievement("First week", "7 days logged", true),
    Achievement("10-day streak", "6 of 10 days", false),
    Achievement("90% month", "84% so far", false)
)

private fun sampleMedicines(a: Pair<Int, Int>, b: Pair<Int, Int>, c: Pair<Int, Int>) = listOf(
    MedicineAdherence(
        "Metformin 500mg", a.first, a.second,
        dosage = "1 tablet, with food", schedule = "8:00 AM and 9:30 PM",
        pillsLeft = 18, daysLeft = 9,
        recent = listOf(true, true, true, false, true, true, true, true, true, true),
        note = "Taking it with breakfast has kept your morning dose steady."
    ),
    MedicineAdherence(
        "Amlodipine 5mg", b.first, b.second,
        dosage = "1 tablet", schedule = "6:00 PM",
        pillsLeft = 22, daysLeft = 22,
        recent = listOf(true, true, false, true, true, true, true, false, true, true)
    ),
    MedicineAdherence(
        "Vitamin D3", c.first, c.second,
        dosage = "1 capsule", schedule = "1:00 PM",
        pillsLeft = 6, daysLeft = 6,
        recent = listOf(true, false, false, true, false, true, true, false, true, true),
        note = "This one slips most often. Pair it with lunch."
    )
)

fun sampleReportData(period: ReportPeriod): ReportData = when (period) {
    ReportPeriod.WEEK -> ReportData(
        adherence = 84, trend = 6, compareLabel = "last week", periodLabel = "This week",
        labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
        points = listOf(0.70f, 0.85f, 0.95f, 0.60f, 0.90f, 0.75f, 0.92f),
        taken = 32, missed = 6, streak = 6, bestStreak = 12,
        medicines = sampleMedicines(13 to 14, 11 to 12, 8 to 12),
        insight = "Thursday is where most of your missed doses hide. Try a reminder 15 minutes earlier that day.",
        rangeLabel = "7 – 13 Dec 2026", goal = 90, onTime = 27, late = 5,
        timeSlots = listOf(
            TimeSlot("Morning", "8:00 AM", 13, 14), TimeSlot("Afternoon", "1:00 PM", 5, 6),
            TimeSlot("Evening", "6:00 PM", 8, 10), TimeSlot("Night", "9:30 PM", 6, 8)
        ),
        recentDays = sampleRecentDays,
        tips = listOf(
            "Set a second reminder for your night dose.",
            "Move Vitamin D3 to lunch so it follows a habit you already have.",
            "Refill Vitamin D3 within 6 days."
        ),
        achievements = sampleAchievements
    )
    ReportPeriod.MONTH -> ReportData(
        adherence = 84, trend = 3, compareLabel = "last month", periodLabel = "This month",
        labels = listOf("W1", "W2", "W3", "W4"),
        points = listOf(0.78f, 0.88f, 0.72f, 0.90f),
        taken = 128, missed = 24, streak = 6, bestStreak = 21,
        medicines = sampleMedicines(52 to 56, 44 to 48, 32 to 48),
        insight = "Week 3 was the rough one. Vitamin D3 is the dose that slips most often.",
        rangeLabel = "December 2026", goal = 90, onTime = 108, late = 20,
        timeSlots = listOf(
            TimeSlot("Morning", "8:00 AM", 52, 56), TimeSlot("Afternoon", "1:00 PM", 20, 24),
            TimeSlot("Evening", "6:00 PM", 32, 40), TimeSlot("Night", "9:30 PM", 24, 32)
        ),
        recentDays = sampleRecentDays,
        tips = listOf(
            "Look at what changed in week 3. Travel or a busy week often explains a dip.",
            "Night doses are your weakest slot. Keep the pack by your toothbrush.",
            "Two more steady weeks gets you to your 90% goal."
        ),
        achievements = sampleAchievements
    )
    ReportPeriod.YEAR -> ReportData(
        adherence = 84, trend = 9, compareLabel = "last year", periodLabel = "This year",
        labels = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D"),
        points = listOf(0.62f, 0.68f, 0.74f, 0.70f, 0.80f, 0.84f, 0.78f, 0.88f, 0.86f, 0.92f, 0.85f, 0.90f),
        taken = 1520, missed = 280, streak = 6, bestStreak = 45,
        medicines = sampleMedicines(630 to 672, 520 to 600, 370 to 528),
        insight = "You've climbed most of the year. Keep this streak going and it will pass your best.",
        rangeLabel = "2026", goal = 90, onTime = 1290, late = 230,
        timeSlots = listOf(
            TimeSlot("Morning", "8:00 AM", 590, 672), TimeSlot("Afternoon", "1:00 PM", 235, 288),
            TimeSlot("Evening", "6:00 PM", 400, 480), TimeSlot("Night", "9:30 PM", 295, 360)
        ),
        recentDays = sampleRecentDays,
        tips = listOf(
            "Your best months were October and August. Repeat what worked then.",
            "Afternoon doses are the weakest slot this year.",
            "A 45-day streak is your record. You are 39 days away."
        ),
        achievements = sampleAchievements
    )
}

// ==========================================
// DESIGN TOKENS (sampled from the Home screen)
// ==========================================
private val RpBg = Color(0xFFF5F8F5)        // screen background
private val RpPrimary = Color(0xFF1F6B53)   // selected day / primary actions
private val RpDone = Color(0xFF2E8B57)
private val RpMint = Color(0xFFE6F0EA)      // normal card
private val RpMintDeep = Color(0xFFCFE3D9)
private val RpPeach = Color(0xFFFEF0E1)     // attention card
private val RpAmber = Color(0xFFE8933A)
private val RpGold = Color(0xFFF4B860)      // accent on dark green
private val RpAmberText = Color(0xFF8A4B0B)
private val RpCoral = Color(0xFFD1584A)
private val RpInk = Color(0xFF1B332B)
private val RpSoft = Color(0xFF5F746B)

private val CardShape = RoundedCornerShape(20.dp)

/** Springy press feedback (immediate response, well under 100 ms). */
private fun Modifier.bounceClick(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "press"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
}

/** Sections arrive one after another, kept under 400 ms each. */
@Composable
private fun Staggered(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val d = index.coerceAtMost(5) * 60
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(350, delayMillis = d)) +
                slideInVertically(tween(350, delayMillis = d)) { it / 6 }
    ) { content() }
}

// ==========================================
// SCREEN
// ==========================================
@Composable
fun HealthReportScreen(
    onBackClick: (() -> Unit)? = null,
    onDownloadClick: () -> Unit = {},
    viewModel: ReportViewModel = hiltViewModel()
) {
    val reportData by viewModel.reportData.collectAsStateWithLifecycle()
    val period by viewModel.selectedPeriod.collectAsStateWithLifecycle()

    HealthReportScreenContent(
        onBackClick = onBackClick,
        onDownloadClick = onDownloadClick,
        period = period,
        data = reportData,
        onPeriodSelected = { viewModel.selectPeriod(it) }
    )
}

/**
 * Order follows the serial position effect and the goal-gradient effect:
 * 1. Answer first: adherence vs goal.  2. Taken / missed.  3. One key insight.
 * 4. Evidence: chart, quality, time of day.  5. Per medicine (expandable).
 * 6. Streak.  7. Next steps + download (the end of the page is remembered).
 */
@Composable
fun HealthReportScreenContent(
    onBackClick: (() -> Unit)? = null,
    onDownloadClick: () -> Unit = {},
    period: ReportPeriod = ReportPeriod.WEEK,
    data: ReportData = sampleReportData(period),
    onPeriodSelected: (ReportPeriod) -> Unit = {}
) {
    var downloadState by remember { mutableStateOf(DownloadState.IDLE) }
    LaunchedEffect(downloadState) {
        when (downloadState) {
            DownloadState.LOADING -> { delay(1500); downloadState = DownloadState.DONE }
            DownloadState.DONE -> { delay(2000); downloadState = DownloadState.IDLE }
            DownloadState.IDLE -> Unit
        }
    }
    val startDownload = {
        if (downloadState == DownloadState.IDLE) {
            downloadState = DownloadState.LOADING
            onDownloadClick()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(RpBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 32.dp)
    ) {
        ReportHeader(data.taken + data.missed, onBackClick, downloadState == DownloadState.IDLE, startDownload)

        Spacer(Modifier.height(24.dp))
        if (data.rangeLabel.isNotBlank()) {
            Text(data.rangeLabel, fontSize = 14.sp, color = RpSoft)
        }
        Text(data.periodLabel, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = RpInk)

        Spacer(Modifier.height(16.dp))
        PeriodTabs(period, onPeriodSelected)

        Spacer(Modifier.height(20.dp))
        Staggered(0) { Hero(data) }

        Spacer(Modifier.height(12.dp))
        Staggered(1) { TakenMissed(data.taken, data.missed) }

        Spacer(Modifier.height(12.dp))
        Staggered(2) { InsightCard(data.insight) }

        if (data.points.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            Staggered(3) { DailyRhythm(data) }
        }

        Spacer(Modifier.height(12.dp))
        Staggered(3) { DoseQuality(data.onTime, data.late, data.missed) }

        if (data.timeSlots.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            Staggered(4) { TimeOfDay(data.timeSlots) }
        }

        Spacer(Modifier.height(28.dp))
        Staggered(5) { MedicinesSection(data.medicines) }

        Spacer(Modifier.height(28.dp))
        Staggered(5) { StreakCard(data.streak, data.bestStreak, data.recentDays) }

        if (data.tips.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            Staggered(5) { TipsCard(data.tips) }
        }

        Spacer(Modifier.height(28.dp))
        DownloadButton(downloadState, startDownload)

        Spacer(Modifier.height(14.dp))
        Text(
            "Based on the doses you logged. Share this report with your doctor, " +
                    "and ask them before changing how you take any medicine.",
            fontSize = 12.sp, lineHeight = 17.sp, color = RpSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        )
    }
}

// ==========================================
// HEADER: same centered title block as Home, 48dp touch targets
// ==========================================
@Composable
private fun ReportHeader(doses: Int, onBack: (() -> Unit)?, canDownload: Boolean, onDownload: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
//        if (onBack != null) {
//            RoundIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Go back", true, onBack)
//        } else {
//            Spacer(Modifier.size(48.dp))
//        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
           // Text("Health report", fontSize = 14.sp, color = RpSoft)
          Text("Check your progress", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RpInk)
      //      Text("$doses doses scheduled", fontSize = 12.sp, color = RpSoft)
        }
     //   RoundIconButton(Icons.Filled.ArrowDownward, "Download report as PDF", canDownload, onDownload)
    }
}

@Composable
private fun RoundIconButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .bounceClick(enabled, onClick)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon, description,
            tint = if (enabled) RpInk else RpSoft.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp)
        )
    }
}

// ==========================================
// PERIOD TABS: same chip pattern as the Home week strip
// ==========================================
@Composable
private fun PeriodTabs(selected: ReportPeriod, onSelected: (ReportPeriod) -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ReportPeriod.entries.forEach { item ->
            val on = item == selected
            val bg by animateColorAsState(if (on) RpPrimary else Color.White, tween(200), label = "tabBg")
            val fg by animateColorAsState(if (on) Color.White else RpSoft, tween(200), label = "tabFg")
            Box(
                Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelected(item) }),
                contentAlignment = Alignment.Center
            ) {
                Text(item.label, fontSize = 15.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, color = fg)
            }
        }
    }
}

// ==========================================
// SHARED PIECES
// ==========================================
@Composable
private fun RpCard(color: Color = RpMint, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(CardShape).background(color).padding(16.dp),
        content = content
    )
}

@Composable
private fun SectionHeader(title: String, subtitle: String? = null) {
    Column(Modifier.padding(bottom = 12.dp)) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RpInk)
        if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = RpSoft)
    }
}

@Composable
private fun ProgressBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
    track: Color = Color.White,
    height: Dp = 8.dp,
    delayMillis: Int = 0
) {
    var shown by remember(fraction) { mutableStateOf(false) }
    LaunchedEffect(fraction) { shown = true }
    val f by animateFloatAsState(
        if (shown) fraction.coerceIn(0f, 1f) else 0f,
        tween(600, delayMillis, FastOutSlowInEasing), label = "bar"
    )
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(track)) {
        Box(Modifier.fillMaxWidth(f).fillMaxHeight().clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
private fun PercentChip(pct: Int, warn: Boolean) {
    Text(
        "$pct%",
        fontSize = 13.sp, fontWeight = FontWeight.Bold,
        color = if (warn) RpAmberText else RpPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** Looks like the "all ˅" chip on Home, used to show the current selection. */
@Composable
private fun ValueChip(text: String) {
    Text(
        text,
        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = RpInk,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}

// ==========================================
// HERO: the one number that matters, plus progress toward the goal
// ==========================================
@Composable
private fun Hero(data: ReportData) {
    val animated by animateIntAsState(data.adherence, tween(700), label = "adherence")
    var shown by remember(data.adherence) { mutableStateOf(false) }
    LaunchedEffect(data.adherence) { shown = true }
    val sweep by animateFloatAsState(
        if (shown) data.adherence / 100f else 0f, tween(900, easing = FastOutSlowInEasing), label = "ring"
    )
    val up = data.trend >= 0
    val reached = data.adherence >= data.goal
    val headline = when {
        reached -> "Goal reached"
        data.adherence >= 80 -> "Steady work"
        else -> "Room to grow"
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(RpPrimary)
            .drawBehind {
                drawCircle(Color.White.copy(alpha = 0.06f), radius = 110.dp.toPx(), center = Offset(size.width, 0f))
                drawCircle(Color.White.copy(alpha = 0.05f), radius = 70.dp.toPx(), center = Offset(size.width * 0.7f, size.height))
            }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(124.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 12.dp.toPx()
                val arc = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2, stroke / 2)
                drawArc(Color.White.copy(alpha = 0.18f), 0f, 360f, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(RpGold, -90f, 360f * sweep, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$animated%", fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("adherence", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
            }
        }
        Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            Text(headline, fontSize = 22.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text(
                if (reached) "You beat your ${data.goal}% goal."
                else "${data.goal - data.adherence} points to reach your ${data.goal}% goal.",
                fontSize = 13.sp, lineHeight = 18.sp, color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (up) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    null, tint = RpGold, modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "${abs(data.trend)} pts vs ${data.compareLabel}",
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1
                )
            }
        }
    }
}

// ==========================================
// TAKEN / MISSED: mint and peach, the same pair as Home's cards
// ==========================================
@Composable
private fun TakenMissed(taken: Int, missed: Int) {
    val t by animateIntAsState(taken, tween(700), label = "taken")
    val m by animateIntAsState(missed, tween(700), label = "missed")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatTile(t, "Doses taken", RpMint, RpPrimary, Icons.Filled.Check, Modifier.weight(1f))
        StatTile(m, "Doses missed", RpPeach, RpAmberText, Icons.Filled.Close, Modifier.weight(1f))
    }
}

@Composable
private fun StatTile(value: Int, label: String, tile: Color, accent: Color, icon: ImageVector, modifier: Modifier) {
    Row(
        modifier.clip(CardShape).background(tile).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 13.sp, color = RpSoft)
            Text("$value", fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, color = RpInk)
        }
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Color.White),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp)) }
    }
}

@Composable
private fun InsightCard(text: String) {
    RpCard(RpPeach) {
        Text("A note for you", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RpAmberText)
        Spacer(Modifier.height(4.dp))
        Text(text, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium, color = RpInk)
    }
}

// ==========================================
// DAILY RHYTHM: tap a bar, dashed line shows your goal
// ==========================================
@Composable
private fun DailyRhythm(data: ReportData) {
    var selected by remember(data) { mutableIntStateOf(data.points.lastIndex) }
    val safe = selected.coerceIn(0, data.points.lastIndex)
    val bestIdx = data.points.indices.maxByOrNull { data.points[it] } ?: 0
    val lowIdx = data.points.indices.minByOrNull { data.points[it] } ?: 0
    val avg = (data.points.average() * 100).roundToInt()
    fun label(i: Int) = data.labels.getOrElse(i) { "" }
    fun pct(i: Int) = (data.points[i] * 100).roundToInt()

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        SectionHeader("Daily rhythm", "Tap a bar to look closer")
        ValueChip("${label(safe)} · ${pct(safe)}%")
    }
    RpCard {
        Box(Modifier.fillMaxWidth().height(168.dp)) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                data.points.forEachIndexed { i, p ->
                    ChartBar(
                        value = p, isSelected = i == safe,
                        description = "${label(i)}, ${pct(i)} percent",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { selected = i }
                    )
                }
            }
            Canvas(Modifier.fillMaxSize()) {
                val y = size.height * (1f - data.goal / 100f)
                drawLine(
                    RpAmber, Offset(0f, y), Offset(size.width, y),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f))
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            data.labels.forEachIndexed { i, l ->
                Text(
                    l, Modifier.weight(1f), textAlign = TextAlign.Center, maxLines = 1,
                    fontSize = 12.sp,
                    fontWeight = if (i == safe) FontWeight.Bold else FontWeight.Normal,
                    color = if (i == safe) RpInk else RpSoft
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Dashed line is your ${data.goal}% goal. Amber bars are below 70%.", fontSize = 12.sp, color = RpSoft)

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStat("Best", "${label(bestIdx)} · ${pct(bestIdx)}%", RpPrimary, Modifier.weight(1f))
            MiniStat("Lowest", "${label(lowIdx)} · ${pct(lowIdx)}%", RpAmberText, Modifier.weight(1f))
            MiniStat("Average", "$avg%", RpInk, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ChartBar(value: Float, isSelected: Boolean, description: String, modifier: Modifier, onClick: () -> Unit) {
    var shown by remember(value) { mutableStateOf(false) }
    LaunchedEffect(value) { shown = true }
    val fraction by animateFloatAsState(if (shown) value else 0f, tween(600, easing = FastOutSlowInEasing), label = "barH")
    val base = if (value < 0.70f) RpAmber else RpPrimary
    val fill by animateColorAsState(if (isSelected) base else base.copy(alpha = 0.35f), tween(200), label = "barC")

    // The whole column is the touch target; the visible capsule is capped at 30dp so it never looks chunky.
    Box(
        modifier
            .bounceClick(onClick = onClick)
            .semantics { contentDescription = description; stateDescription = if (isSelected) "Selected" else "" },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            Modifier
                .widthIn(max = 30.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(Color.White),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(Modifier.fillMaxWidth().fillMaxHeight(fraction).clip(RoundedCornerShape(50)).background(fill))
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, valueColor: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Color.White).padding(10.dp)) {
        Text(label, fontSize = 12.sp, color = RpSoft)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1)
    }
}

// ==========================================
// DOSE QUALITY: on time / late / missed, labelled so colour is never the only cue
// ==========================================
@Composable
private fun DoseQuality(onTime: Int, late: Int, missed: Int) {
    val total = (onTime + late + missed).coerceAtLeast(1)
    var shown by remember(onTime, late, missed) { mutableStateOf(false) }
    LaunchedEffect(onTime, late, missed) { shown = true }
    val reveal by animateFloatAsState(if (shown) 1f else 0f, tween(700, easing = FastOutSlowInEasing), label = "quality")

    RpCard {
        Text("Dose quality", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RpInk)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(50)).background(Color.White)) {
            Row(Modifier.fillMaxWidth(reveal).fillMaxHeight()) {
                listOf(onTime to RpPrimary, late to RpAmber, missed to RpCoral).forEach { (n, c) ->
                    if (n > 0) Box(Modifier.weight(n.toFloat()).fillMaxHeight().background(c))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LegendItem("On time", onTime, total, RpPrimary, Modifier.weight(1f))
            LegendItem("Late", late, total, RpAmber, Modifier.weight(1f))
            LegendItem("Missed", missed, total, RpCoral, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LegendItem(label: String, count: Int, total: Int, color: Color, modifier: Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, color = RpSoft)
        }
        Text("$count", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RpInk)
        Text("${(count * 100f / total).roundToInt()}%", fontSize = 12.sp, color = RpSoft)
    }
}

// ==========================================
// TIME OF DAY: the Home timeline pattern (time on the left, card on the right)
// ==========================================
@Composable
private fun TimeOfDay(slots: List<TimeSlot>) {
    val weakest = slots.minByOrNull { it.percent }
    val flagged = weakest != null && weakest.percent < 85

    SectionHeader("Time of day", "When doses go smoothly, and when they slip")
    slots.forEachIndexed { i, slot ->
        val warn = flagged && slot == weakest
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Text(
                slot.time, fontSize = 13.sp, color = RpSoft,
                modifier = Modifier.width(68.dp).padding(top = 16.dp)
            )
            Box(Modifier.width(1.dp).fillMaxHeight().background(RpMintDeep))
            Box(Modifier.padding(start = 14.dp, bottom = if (i == slots.lastIndex) 0.dp else 12.dp)) {
                RpCard(if (warn) RpPeach else RpMint) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(slot.label, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RpInk, modifier = Modifier.weight(1f))
                        PercentChip(slot.percent, warn)
                    }
                    Spacer(Modifier.height(10.dp))
                    ProgressBar(slot.percent / 100f, if (warn) RpAmber else RpPrimary, delayMillis = i * 80)
                    Spacer(Modifier.height(6.dp))
                    Text("${slot.taken} of ${slot.total} doses", fontSize = 12.sp, color = RpSoft)
                    if (warn) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Warning, null, tint = RpAmberText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Weakest slot. A reminder just before ${slot.time} could help.",
                                fontSize = 13.sp, lineHeight = 18.sp, color = RpInk
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// BY MEDICINE: tap to expand (details stay hidden until wanted)
// ==========================================
@Composable
private fun MedicinesSection(medicines: List<MedicineAdherence>) {
    SectionHeader("By medicine", "Tap a medicine for details")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        medicines.forEachIndexed { i, m -> MedicineCard(m, i) }
    }
}

@Composable
private fun MedicineCard(m: MedicineAdherence, index: Int) {
    val pct = m.percent
    val warn = pct < 70
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, tween(250), label = "chevron")

    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(if (warn) RpPeach else RpMint)
            .bounceClick { expanded = !expanded }
            .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    m.name.take(1).uppercase(), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    color = if (warn) RpAmberText else RpPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(m.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RpInk)
                Text("${m.taken} of ${m.total} doses", fontSize = 13.sp, color = RpSoft)
            }
            PercentChip(pct, warn)
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Filled.KeyboardArrowDown, if (expanded) "Hide details" else "Show details",
                tint = RpSoft, modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = rotation }
            )
        }
        Spacer(Modifier.height(10.dp))
        ProgressBar(pct / 100f, if (warn) RpAmber else RpPrimary, delayMillis = index * 80)

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(250)) + fadeIn(tween(250)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
        ) { MedicineDetails(m) }
    }
}

@Composable
private fun MedicineDetails(m: MedicineAdherence) {
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (m.dosage.isNotBlank()) DetailLine("Dose", m.dosage)
        if (m.schedule.isNotBlank()) DetailLine("Schedule", m.schedule)
        DetailLine("Missed", "${m.total - m.taken} of ${m.total} doses")

        if (m.recent.isNotEmpty()) {
            Text("Last ${m.recent.size} doses (oldest to newest)", fontSize = 12.sp, color = RpSoft)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                m.recent.forEach { taken ->
                    Box(
                        Modifier.size(20.dp).clip(CircleShape).background(if (taken) RpPrimary else RpCoral),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (taken) Icons.Filled.Check else Icons.Filled.Close,
                            if (taken) "Taken" else "Missed",
                            tint = Color.White, modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        if (m.daysLeft >= 0) {
            val low = m.daysLeft <= 7
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (low) RpPeach else RpMint).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (low) Icons.Filled.Warning else Icons.Filled.Check, null,
                    tint = if (low) RpAmberText else RpPrimary, modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    if (low) "${m.pillsLeft} left, about ${m.daysLeft} days. Time to refill."
                    else "${m.pillsLeft} left, about ${m.daysLeft} days of supply.",
                    fontSize = 13.sp, color = RpInk
                )
            }
        }
        if (m.note.isNotBlank()) Text(m.note, fontSize = 13.sp, lineHeight = 18.sp, color = RpInk)
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = RpSoft)
        Spacer(Modifier.width(12.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = RpInk, textAlign = TextAlign.End)
    }
}

// ==========================================
// STREAK
// ==========================================
@Composable
private fun StreakCard(streak: Int, best: Int, recent: List<RecentDay>) {
    val target = if (best <= 0) 0f else (streak.toFloat() / best).coerceIn(0f, 1f)

    SectionHeader("Streak")
    RpCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Column {
                Text("Current streak", fontSize = 13.sp, color = RpSoft)
                Text("$streak days", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = RpInk)
            }
            ValueChip("Best: $best days")
        }
        Spacer(Modifier.height(12.dp))
        ProgressBar(target, RpAmber, height = 10.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            if (streak >= best) "You are at your best streak." else "${best - streak} more days to match your best.",
            fontSize = 13.sp, color = RpSoft
        )

        if (recent.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("Last 7 days", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RpInk)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                recent.forEach { day ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        DayDot(day.status)
                        Spacer(Modifier.height(4.dp))
                        Text(day.label, fontSize = 12.sp, color = RpSoft, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                DotKey(RpPrimary, "All taken")
                DotKey(RpAmber, "Some missed")
                DotKey(RpCoral, "None taken")
            }
        }
    }
}

@Composable
private fun DayDot(status: DayStatus) {
    val bg = when (status) {
        DayStatus.FULL -> RpPrimary
        DayStatus.PARTIAL -> RpAmber
        DayStatus.MISSED -> RpCoral
        DayStatus.NONE -> Color.White
    }
    Box(Modifier.size(36.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        when (status) {
            DayStatus.FULL -> Icon(Icons.Filled.Check, "All taken", tint = Color.White, modifier = Modifier.size(18.dp))
            DayStatus.PARTIAL -> Text("!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RpInk)
            DayStatus.MISSED -> Icon(Icons.Filled.Close, "None taken", tint = Color.White, modifier = Modifier.size(18.dp))
            DayStatus.NONE -> Unit
        }
    }
}

@Composable
private fun DotKey(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 12.sp, color = RpSoft)
    }
}

// ==========================================
// TIPS
// ==========================================
@Composable
private fun TipsCard(tips: List<String>) {
    SectionHeader("What to try next", "Small steps that help most")
    RpCard {
        tips.forEachIndexed { i, tip ->
            Row(Modifier.fillMaxWidth().padding(top = if (i == 0) 0.dp else 14.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RpPrimary)
                }
                Spacer(Modifier.width(12.dp))
                Text(tip, fontSize = 15.sp, lineHeight = 21.sp, color = RpInk, modifier = Modifier.weight(1f))
            }
        }
    }
}

// ==========================================
// DOWNLOAD: full-width, 56dp, clear state feedback
// ==========================================
@Composable
private fun DownloadButton(state: DownloadState, onClick: () -> Unit) {
    val container by animateColorAsState(if (state == DownloadState.DONE) RpDone else RpPrimary, tween(250), label = "dl")
    val title = when (state) {
        DownloadState.IDLE -> "Download report (PDF)"
        DownloadState.LOADING -> "Putting your report together"
        DownloadState.DONE -> "Report saved"
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .bounceClick(enabled = state == DownloadState.IDLE, onClick = onClick)
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            if (state == DownloadState.DONE) Icons.Filled.Check else Icons.Filled.ArrowDownward,
            null, tint = Color.White, modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

// ==========================================
// PREVIEWS
// ==========================================
@Preview(showBackground = true, showSystemUi = true, name = "Health Report · Week")
@Composable
private fun HealthReportScreenPreview() {
    HealthReportScreenContent(onBackClick = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "Health Report · Month")
@Composable
private fun HealthReportScreenMonthPreview() {
    HealthReportScreenContent(onBackClick = {}, period = ReportPeriod.MONTH)
}