package com.example.madicare.UI.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
// MODELS
// Every new field has a default, so your existing ViewModel keeps compiling.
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
    val pillsLeft: Int = -1,          // -1 = unknown
    val daysLeft: Int = -1,           // -1 = unknown
    val recent: List<Boolean> = emptyList(), // newest last; true = taken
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
    // New detail
    val rangeLabel: String = "",
    val goal: Int = 90,
    val onTime: Int = taken,
    val late: Int = 0,
    val timeSlots: List<TimeSlot> = emptyList(),
    val recentDays: List<RecentDay> = emptyList(),
    val tips: List<String> = emptyList(),
    val achievements: List<Achievement> = emptyList()
)

// ---- sample data ----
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
// LOOK (same soft mist / deep teal / amber as Home and My Medicines)
// ==========================================
private val HmMist = Color(0xFFF3F7F6)
private val HmTint = Color(0xFFDDEBEC)
private val HmTintDeep = Color(0xFFC3DCDF)
private val HmDeep = Color(0xFF12383C)
private val HmTeal = Color(0xFF2F8F94)
private val HmAmber = Color(0xFFF0A24B)
private val HmAmberText = Color(0xFF8A4F08)
private val HmCoral = Color(0xFFD9694F)
private val HmSoft = HmDeep.copy(alpha = 0.58f)

/** Springy press feedback: shrinks slightly while held, then pops back. */
private fun Modifier.bounceClick(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "press"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
}

/** Fades and slides content in, delayed by [index] so sections arrive one after another. */
@Composable
private fun Staggered(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val delay = index.coerceAtMost(6) * 80
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(420, delayMillis = delay)) +
                slideInVertically(tween(420, delayMillis = delay)) { it / 4 }
    ) { content() }
}

/** Two capsules that bob and tilt gently, drawn with Canvas. */
@Composable
private fun FloatingPills(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "float")
    val bob by transition.animateFloat(
        initialValue = -7f, targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val tilt by transition.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    Canvas(modifier) {
        fun capsule(center: Offset, w: Float, h: Float, deg: Float, left: Color, right: Color) {
            rotate(deg, pivot = center) {
                val topLeft = Offset(center.x - w / 2f, center.y - h / 2f)
                val radius = CornerRadius(h / 2f)
                drawRoundRect(left, topLeft, Size(w, h), radius)
                clipRect(left = center.x) { drawRoundRect(right, topLeft, Size(w, h), radius) }
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(topLeft.x + h * 0.25f, topLeft.y + h * 0.16f),
                    size = Size(w * 0.46f, h * 0.13f),
                    cornerRadius = CornerRadius(h * 0.065f)
                )
            }
        }
        capsule(
            Offset(size.width * 0.58f, size.height * 0.32f + bob),
            size.width * 0.62f, size.width * 0.27f, -28f + tilt,
            Color(0xFFF6F2EA), HmAmber
        )
        capsule(
            Offset(size.width * 0.42f, size.height * 0.74f - bob),
            size.width * 0.5f, size.width * 0.22f, 24f - tilt,
            HmTint, Color(0xFF6FB3B8)
        )
    }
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

    Box(Modifier.fillMaxSize().background(HmMist)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 140.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBackClick != null) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .bounceClick(onClick = onBackClick)
                            .shadow(
                                6.dp, CircleShape,
                                ambientColor = HmDeep.copy(alpha = 0.12f), spotColor = HmDeep.copy(alpha = 0.2f)
                            )
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = HmDeep, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                }
                Column {
                    Text("Health report", fontSize = 30.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
                    Text("Your medication insights", fontSize = 13.sp, color = HmSoft)
                }
            }

            Spacer(Modifier.height(20.dp))
            PeriodSelector(period, onPeriodSelected)

            if (data.rangeLabel.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                RangeChip(data.rangeLabel)
            }

            Spacer(Modifier.height(18.dp))
            Staggered(0) { Hero(data) }

            Spacer(Modifier.height(14.dp))
            Staggered(1) { TakenMissed(data.taken, data.missed) }

            Spacer(Modifier.height(14.dp))
            Staggered(2) { DoseQualityCard(data.onTime, data.late, data.missed) }

            Spacer(Modifier.height(14.dp))
            Staggered(3) { PillChart(data) }

            if (data.timeSlots.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Staggered(4) { TimeOfDayCard(data.timeSlots) }
            }

            Spacer(Modifier.height(14.dp))
            Staggered(5) { StreakCard(data.streak, data.bestStreak, data.recentDays) }

            Spacer(Modifier.height(14.dp))
            Staggered(6) { MedicinesCard(data.medicines) }

            if (data.achievements.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Staggered(6) { AchievementsCard(data.achievements) }
            }

            if (data.tips.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Staggered(6) { TipsCard(data.tips) }
            }

            Spacer(Modifier.height(14.dp))
            Staggered(6) { InsightCard(data.insight) }

            Spacer(Modifier.height(18.dp))
            Text(
                "Based on the doses you logged. Share this report with your doctor, " +
                        "and ask them before changing how you take any medicine.",
                fontSize = 12.sp, lineHeight = 17.sp, color = HmSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
            )
        }

        // Soft fade so content doesn't collide with the button
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(130.dp)
                .background(Brush.verticalGradient(listOf(HmMist.copy(alpha = 0f), HmMist)))
        )

        DownloadButton(
            state = downloadState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            downloadState = DownloadState.LOADING
            onDownloadClick()
        }
    }
}

// ==========================================
// SMALL SHARED PIECES
// ==========================================
@Composable
private fun RangeChip(text: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(HmTint)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.DateRange, null, tint = HmTeal, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HmDeep)
    }
}

/** A rounded track with a bar that grows in when it first appears. */
@Composable
private fun ProgressBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    delayMillis: Int = 0
) {
    var shown by remember(fraction) { mutableStateOf(false) }
    LaunchedEffect(fraction) { shown = true }
    val f by animateFloatAsState(
        if (shown) fraction.coerceIn(0f, 1f) else 0f,
        tween(800, delayMillis, FastOutSlowInEasing), label = "bar"
    )
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(HmTint)) {
        Box(Modifier.fillMaxWidth(f).fillMaxHeight().clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
private fun PercentPill(pct: Int, warn: Boolean) {
    Text(
        "$pct%",
        fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
        color = if (warn) HmAmberText else HmTeal,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (warn) HmAmber.copy(alpha = 0.22f) else HmTeal.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
private fun SectionTitle(title: String, subtitle: String? = null) {
    Text(title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
    if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = HmSoft)
}

// ==========================================
// PERIOD SELECTOR: pill that slides between Week / Month / Year
// ==========================================
@Composable
private fun PeriodSelector(selected: ReportPeriod, onSelected: (ReportPeriod) -> Unit) {
    val shape = RoundedCornerShape(50)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, HmTintDeep, shape)
            .padding(4.dp)
    ) {
        val segment = maxWidth / ReportPeriod.entries.size
        val offsetX by animateDpAsState(
            targetValue = segment * selected.ordinal,
            animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow),
            label = "pill"
        )

        Box(
            Modifier
                .offset(x = offsetX)
                .width(segment)
                .height(44.dp)
                .clip(shape)
                .background(HmDeep)
        )

        Row(Modifier.fillMaxWidth()) {
            ReportPeriod.entries.forEach { item ->
                val on = item == selected
                val color by animateColorAsState(if (on) Color.White else HmSoft, tween(200), label = "tabText")
                Box(
                    Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelected(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        item.label, fontSize = 14.sp, color = color,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ==========================================
// HERO: big adherence number + progress toward your goal
// ==========================================
@Composable
private fun Hero(data: ReportData) {
    val animated by animateIntAsState(data.adherence, tween(900), label = "adherence")
    val up = data.trend >= 0

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 12.dp))
            .background(HmDeep)
    ) {
        FloatingPills(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 6.dp)
                .size(width = 130.dp, height = 120.dp)
        )

        Column(Modifier.padding(22.dp)) {
            Text("Adherence · ${data.periodLabel}", fontSize = 13.sp, color = Color.White.copy(alpha = 0.65f))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "$animated",
                    fontSize = 84.sp, lineHeight = 84.sp, fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    "%",
                    fontSize = 30.sp, fontWeight = FontWeight.Medium,
                    color = HmAmber,
                    modifier = Modifier.padding(start = 3.dp, bottom = 12.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                if (data.adherence >= 80) "of your doses taken. Steady work."
                else "of your doses taken. Room to grow.",
                fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (up) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    null, tint = HmAmber, modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${abs(data.trend)} points from ${data.compareLabel}",
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White
                )
            }
            Spacer(Modifier.height(20.dp))
            GoalTrack(data.adherence, data.goal)
        }
    }
}

@Composable
private fun GoalTrack(value: Int, goal: Int) {
    var shown by remember(value) { mutableStateOf(false) }
    LaunchedEffect(value) { shown = true }
    val fill by animateFloatAsState(
        if (shown) value / 100f else 0f, tween(900, easing = FastOutSlowInEasing), label = "goal"
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Your goal: $goal%", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
        Text(
            if (value >= goal) "Goal reached" else "${goal - value} points to go",
            fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HmAmber
        )
    }
    Spacer(Modifier.height(8.dp))
    BoxWithConstraints(Modifier.fillMaxWidth().height(10.dp)) {
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.15f)))
        Box(Modifier.fillMaxWidth(fill).fillMaxHeight().clip(RoundedCornerShape(50)).background(HmAmber))
        Box(
            Modifier
                .offset(x = maxWidth * (goal / 100f) - 1.dp)
                .width(2.dp)
                .fillMaxHeight()
                .background(Color.White)
        )
    }
}

// ==========================================
// TAKEN / MISSED: two soft tiles
// ==========================================
@Composable
private fun TakenMissed(taken: Int, missed: Int) {
    val t by animateIntAsState(taken, tween(900), label = "taken")
    val m by animateIntAsState(missed, tween(900), label = "missed")

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        StatTile(
            value = t, label = "doses taken",
            tileColor = HmTint, accent = HmTeal, icon = Icons.Filled.Check,
            modifier = Modifier.weight(1f)
        )
        StatTile(
            value = m, label = "doses missed",
            tileColor = HmAmber.copy(alpha = 0.22f), accent = HmAmberText, icon = Icons.Filled.Close,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatTile(
    value: Int,
    label: String,
    tileColor: Color,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(28.dp))
            .background(tileColor)
            .padding(18.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("$value", fontSize = 38.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
        Text(label, fontSize = 13.sp, color = HmSoft)
    }
}

// ==========================================
// DOSE QUALITY: on time vs late vs missed in one stacked bar
// ==========================================
@Composable
private fun DoseQualityCard(onTime: Int, late: Int, missed: Int) {
    val total = (onTime + late + missed).coerceAtLeast(1)
    var shown by remember(onTime, late, missed) { mutableStateOf(false) }
    LaunchedEffect(onTime, late, missed) { shown = true }
    val reveal by animateFloatAsState(
        if (shown) 1f else 0f, tween(900, easing = FastOutSlowInEasing), label = "quality"
    )

    SoftCard {
        SectionTitle("Dose quality", "$total doses were scheduled")
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(50)).background(HmTint)) {
            Row(Modifier.fillMaxWidth(reveal).fillMaxHeight()) {
                listOf(onTime to HmTeal, late to HmAmber, missed to HmCoral).forEach { (n, c) ->
                    if (n > 0) Box(Modifier.weight(n.toFloat()).fillMaxHeight().background(c))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LegendItem("On time", onTime, total, HmTeal, Modifier.weight(1f))
            LegendItem("Late", late, total, HmAmber, Modifier.weight(1f))
            LegendItem("Missed", missed, total, HmCoral, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LegendItem(label: String, count: Int, total: Int, color: Color, modifier: Modifier) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, color = HmSoft)
        }
        Text("$count", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
        Text("${(count * 100f / total).roundToInt()}% of doses", fontSize = 11.sp, color = HmSoft)
    }
}

// ==========================================
// PILL CHART: tap a capsule to read it, plus best / lowest / average
// ==========================================
@Composable
private fun PillChart(data: ReportData) {
    var selected by remember(data) { mutableIntStateOf(data.points.lastIndex) }
    val safe = selected.coerceIn(0, data.points.lastIndex)
    val bestIdx = data.points.indices.maxByOrNull { data.points[it] } ?: 0
    val lowIdx = data.points.indices.minByOrNull { data.points[it] } ?: 0
    val avg = (data.points.average() * 100).roundToInt()

    SoftCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                SectionTitle("Daily rhythm", "Tap a pill to look closer")
            }
            Text(
                text = "${data.labels[safe]} · ${(data.points[safe] * 100).roundToInt()}%",
                fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(HmDeep)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            data.points.forEachIndexed { i, p ->
                PillBar(
                    value = p,
                    isSelected = i == safe,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    onClick = { selected = i }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            data.labels.forEachIndexed { i, label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    fontWeight = if (i == safe) FontWeight.Bold else FontWeight.Normal,
                    color = if (i == safe) HmDeep else HmSoft,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStat("Best", "${data.labels[bestIdx]} · ${(data.points[bestIdx] * 100).roundToInt()}%", HmTeal, Modifier.weight(1f))
            MiniStat("Lowest", "${data.labels[lowIdx]} · ${(data.points[lowIdx] * 100).roundToInt()}%", HmAmberText, Modifier.weight(1f))
            MiniStat("Average", "$avg%", HmDeep, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, valueColor: Color, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(HmMist)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, fontSize = 11.sp, color = HmSoft)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = valueColor, maxLines = 1)
    }
}

@Composable
private fun PillBar(value: Float, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    var shown by remember(value) { mutableStateOf(false) }
    LaunchedEffect(value) { shown = true }
    val fraction by animateFloatAsState(
        if (shown) value else 0f, tween(700, easing = FastOutSlowInEasing), label = "pill"
    )
    val base = if (value < 0.70f) HmAmber else HmTeal
    val fill by animateColorAsState(
        if (isSelected) (if (value < 0.70f) HmAmber else HmDeep) else base.copy(alpha = 0.4f),
        tween(200), label = "pillFill"
    )

    Box(
        modifier = modifier
            .bounceClick(onClick = onClick)
            .clip(RoundedCornerShape(50))
            .background(HmTint),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction)
                .clip(RoundedCornerShape(50))
                .background(fill)
        )
    }
}

// ==========================================
// TIME OF DAY: which part of the day is strongest
// ==========================================
@Composable
private fun TimeOfDayCard(slots: List<TimeSlot>) {
    val weakest = slots.minByOrNull { it.percent }
    val flagged = weakest != null && weakest.percent < 85

    SoftCard {
        SectionTitle("Time of day", "When doses go smoothly, and when they slip")
        Spacer(Modifier.height(4.dp))
        slots.forEachIndexed { i, slot ->
            val warn = flagged && slot == weakest
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.width(88.dp)) {
                    Text(slot.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HmDeep)
                    Text(slot.time, fontSize = 11.sp, color = HmSoft)
                }
                Column(Modifier.weight(1f)) {
                    ProgressBar(slot.percent / 100f, if (warn) HmAmber else HmTeal, delayMillis = i * 100)
                    Spacer(Modifier.height(4.dp))
                    Text("${slot.taken} of ${slot.total} doses", fontSize = 11.sp, color = HmSoft)
                }
                Spacer(Modifier.width(12.dp))
                PercentPill(slot.percent, warn)
            }
        }
        if (flagged && weakest != null) {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(HmAmber.copy(alpha = 0.2f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Warning, null, tint = HmAmberText, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "${weakest.label} doses are your weakest at ${weakest.percent}%. " +
                            "A reminder just before ${weakest.time} could help.",
                    fontSize = 13.sp, lineHeight = 18.sp, color = HmDeep
                )
            }
        }
    }
}

// ==========================================
// STREAK: current vs best, plus the last seven days
// ==========================================
@Composable
private fun StreakCard(streak: Int, best: Int, recent: List<RecentDay>) {
    val target = if (best <= 0) 0f else (streak.toFloat() / best).coerceIn(0f, 1f)

    SoftCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Column {
                Text("Current streak", fontSize = 13.sp, color = HmSoft)
                Text("$streak days", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
            }
            Text(
                "Best: $best days",
                fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HmAmberText,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(HmAmber.copy(alpha = 0.25f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        ProgressBar(target, HmAmber, height = 12.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            if (streak >= best) "You are at your best streak." else "${best - streak} more days to match your best.",
            fontSize = 12.sp, color = HmSoft
        )

        if (recent.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("Last 7 days", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HmDeep)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                recent.forEach { day ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        DayDot(day.status)
                        Spacer(Modifier.height(5.dp))
                        Text(day.label, fontSize = 11.sp, color = HmSoft, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                DotKey(HmTeal, "All taken")
                DotKey(HmAmber, "Some missed")
                DotKey(HmCoral, "None taken")
            }
        }
    }
}

@Composable
private fun DayDot(status: DayStatus) {
    val bg = when (status) {
        DayStatus.FULL -> HmTeal
        DayStatus.PARTIAL -> HmAmber
        DayStatus.MISSED -> HmCoral
        DayStatus.NONE -> HmTint
    }
    Box(Modifier.size(32.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        when (status) {
            DayStatus.FULL -> Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
            DayStatus.PARTIAL -> Text("!", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
            DayStatus.MISSED -> Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
            DayStatus.NONE -> Unit
        }
    }
}

@Composable
private fun DotKey(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 11.sp, color = HmSoft)
    }
}

// ==========================================
// MEDICINES: tap a row to open its details
// ==========================================
@Composable
private fun MedicinesCard(medicines: List<MedicineAdherence>) {
    SoftCard {
        SectionTitle("By medicine", "Tap a medicine for details")
        medicines.forEachIndexed { index, medicine ->
            MedicineRow(medicine, index)
        }
    }
}

@Composable
private fun MedicineRow(medicine: MedicineAdherence, index: Int) {
    val pct = medicine.percent
    val warn = pct < 70
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, tween(250), label = "chevron")

    if (index > 0) {
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(HmTint))
    }

    Column(Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Row(
            Modifier.fillMaxWidth().bounceClick { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(medicine.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = HmDeep)
                Text("${medicine.taken} of ${medicine.total} doses", fontSize = 12.sp, color = HmSoft)
            }
            PercentPill(pct, warn)
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Filled.KeyboardArrowDown,
                if (expanded) "Hide details" else "Show details",
                tint = HmSoft,
                modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = rotation }
            )
        }
        Spacer(Modifier.height(9.dp))
        ProgressBar(pct / 100f, if (warn) HmAmber else HmTeal, delayMillis = index * 100)

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(260)) + fadeIn(tween(260)),
            exit = shrinkVertically(tween(220)) + fadeOut(tween(160))
        ) {
            MedicineDetails(medicine)
        }
    }
}

@Composable
private fun MedicineDetails(m: MedicineAdherence) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(HmMist)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (m.dosage.isNotBlank()) DetailLine("Dose", m.dosage)
        if (m.schedule.isNotBlank()) DetailLine("Schedule", m.schedule)
        DetailLine("Missed", "${m.total - m.taken} of ${m.total} doses")

        if (m.recent.isNotEmpty()) {
            Text("Last ${m.recent.size} doses", fontSize = 12.sp, color = HmSoft)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                m.recent.forEach { taken ->
                    Box(
                        Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (taken) HmTeal else HmCoral.copy(alpha = 0.3f))
                            .border(1.5.dp, if (taken) HmTeal else HmCoral, CircleShape)
                    )
                }
            }
            Text("Oldest on the left, newest on the right.", fontSize = 11.sp, color = HmSoft)
        }

        if (m.daysLeft >= 0) {
            val low = m.daysLeft <= 7
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (low) HmAmber.copy(alpha = 0.25f) else HmTint)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (low) Icons.Filled.Warning else Icons.Filled.Check,
                    null, tint = if (low) HmAmberText else HmTeal, modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    if (low) "${m.pillsLeft} left, about ${m.daysLeft} days. Time to refill."
                    else "${m.pillsLeft} left, about ${m.daysLeft} days of supply.",
                    fontSize = 13.sp, color = HmDeep
                )
            }
        }

        if (m.note.isNotBlank()) {
            Text(m.note, fontSize = 13.sp, lineHeight = 18.sp, color = HmDeep)
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = HmSoft)
        Spacer(Modifier.width(12.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HmDeep, textAlign = TextAlign.End)
    }
}

// ==========================================
// MILESTONES
// ==========================================
@Composable
private fun AchievementsCard(items: List<Achievement>) {
    SoftCard {
        SectionTitle("Milestones", "${items.count { it.unlocked }} of ${items.size} reached")
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { item ->
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(if (item.unlocked) HmAmber.copy(alpha = 0.3f) else HmTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Star, null,
                            tint = if (item.unlocked) HmAmberText else HmSoft.copy(alpha = 0.45f),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        item.title, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        color = if (item.unlocked) HmDeep else HmSoft, textAlign = TextAlign.Center
                    )
                    Text(item.detail, fontSize = 11.sp, color = HmSoft, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// ==========================================
// TIPS
// ==========================================
@Composable
private fun TipsCard(tips: List<String>) {
    SoftCard {
        SectionTitle("What to try next")
        tips.forEachIndexed { i, tip ->
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.Top) {
                Box(
                    Modifier.size(26.dp).clip(CircleShape).background(HmTint),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
                }
                Spacer(Modifier.width(12.dp))
                Text(tip, fontSize = 14.sp, lineHeight = 20.sp, color = HmDeep, modifier = Modifier.weight(1f))
            }
        }
    }
}

// ==========================================
// INSIGHT
// ==========================================
@Composable
private fun InsightCard(text: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 36.dp))
            .background(HmAmber.copy(alpha = 0.22f))
            .padding(22.dp)
    ) {
        Text("A note for you", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HmAmberText)
        Spacer(Modifier.height(6.dp))
        Text(text, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = HmDeep)
    }
}

// ==========================================
// SHARED CARD + DOWNLOAD BUTTON
// ==========================================
@Composable
private fun SoftCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(
                10.dp, shape,
                ambientColor = HmDeep.copy(alpha = 0.08f), spotColor = HmDeep.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(Color.White)
            .padding(18.dp),
        content = content
    )
}

@Composable
private fun DownloadButton(state: DownloadState, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val container by animateColorAsState(
        if (state == DownloadState.DONE) HmTeal else HmDeep, tween(300), label = "dl"
    )
    val title = when (state) {
        DownloadState.IDLE -> "Download report (PDF)"
        DownloadState.LOADING -> "Putting your report together"
        DownloadState.DONE -> "Report saved"
    }

    Row(
        modifier
            .fillMaxWidth()
            .bounceClick(enabled = state == DownloadState.IDLE, onClick = onClick)
            .shadow(
                18.dp, RoundedCornerShape(50),
                ambientColor = HmDeep.copy(alpha = 0.2f), spotColor = HmDeep.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(HmAmber),
            contentAlignment = Alignment.Center
        ) {
            if (state == DownloadState.DONE) {
                Icon(Icons.Filled.Check, null, tint = HmDeep, modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Filled.ArrowDownward, "Download", tint = HmDeep, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
    }
}

// ==========================================
// PREVIEWS
// ==========================================
@Preview(showBackground = true, showSystemUi = true, name = "Health Reports · Week")
@Composable
private fun HealthReportScreenPreview() {
    HealthReportScreenContent(onBackClick = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "Health Reports · Month")
@Composable
private fun HealthReportScreenMonthPreview() {
    HealthReportScreenContent(onBackClick = {}, period = ReportPeriod.MONTH)
}