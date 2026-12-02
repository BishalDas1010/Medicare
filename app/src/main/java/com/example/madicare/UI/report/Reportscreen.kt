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
import androidx.compose.animation.fadeIn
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

// ==========================================
// MODELS (unchanged, so your ViewModel keeps working)
// ==========================================
enum class ReportPeriod(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year")
}

private enum class DownloadState { IDLE, LOADING, DONE }

data class MedicineAdherence(
    val name: String,
    val taken: Int,
    val total: Int
) {
    val percent: Int get() = if (total == 0) 0 else (taken * 100f / total).roundToInt()
}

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
    val insight: String
)

fun sampleReportData(period: ReportPeriod): ReportData = when (period) {
    ReportPeriod.WEEK -> ReportData(
        adherence = 84, trend = 6, compareLabel = "last week", periodLabel = "This week",
        labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
        points = listOf(0.70f, 0.85f, 0.95f, 0.60f, 0.90f, 0.75f, 0.92f),
        taken = 32, missed = 6, streak = 6, bestStreak = 12,
        medicines = listOf(
            MedicineAdherence("Metformin 500mg", 13, 14),
            MedicineAdherence("Amlodipine 5mg", 11, 12),
            MedicineAdherence("Vitamin D3", 8, 12)
        ),
        insight = "Thursday is where most of your missed doses hide. Try a reminder 15 minutes earlier that day."
    )
    ReportPeriod.MONTH -> ReportData(
        adherence = 84, trend = 3, compareLabel = "last month", periodLabel = "This month",
        labels = listOf("W1", "W2", "W3", "W4"),
        points = listOf(0.78f, 0.88f, 0.72f, 0.90f),
        taken = 128, missed = 24, streak = 6, bestStreak = 21,
        medicines = listOf(
            MedicineAdherence("Metformin 500mg", 52, 56),
            MedicineAdherence("Amlodipine 5mg", 44, 48),
            MedicineAdherence("Vitamin D3", 32, 48)
        ),
        insight = "Week 3 was the rough one. Vitamin D3 is the dose that slips most often."
    )
    ReportPeriod.YEAR -> ReportData(
        adherence = 84, trend = 9, compareLabel = "last year", periodLabel = "This year",
        labels = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D"),
        points = listOf(0.62f, 0.68f, 0.74f, 0.70f, 0.80f, 0.84f, 0.78f, 0.88f, 0.86f, 0.92f, 0.85f, 0.90f),
        taken = 1520, missed = 280, streak = 6, bestStreak = 45,
        medicines = listOf(
            MedicineAdherence("Metformin 500mg", 630, 672),
            MedicineAdherence("Amlodipine 5mg", 520, 600),
            MedicineAdherence("Vitamin D3", 370, 528)
        ),
        insight = "You've climbed most of the year. Keep this streak going and it will pass your best."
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
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(420, delayMillis = index * 80)) +
                slideInVertically(tween(420, delayMillis = index * 80)) { it / 4 }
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

            Spacer(Modifier.height(18.dp))
            Staggered(0) { Hero(data) }

            Spacer(Modifier.height(14.dp))
            Staggered(1) { PillChart(data) }

            Spacer(Modifier.height(14.dp))
            Staggered(2) { TakenMissed(data.taken, data.missed) }

            Spacer(Modifier.height(14.dp))
            Staggered(3) { StreakCard(data.streak, data.bestStreak) }

            Spacer(Modifier.height(14.dp))
            Staggered(4) { MedicinesCard(data.medicines) }

            Spacer(Modifier.height(14.dp))
            Staggered(5) { InsightCard(data.insight) }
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
// HERO: big adherence number on deep teal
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
                if (data.adherence >= 80) "of your doses taken on time. Steady work."
                else "of your doses taken on time. Room to grow.",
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
        }
    }
}

// ==========================================
// PILL CHART: tap a capsule to read it
// ==========================================
@Composable
private fun PillChart(data: ReportData) {
    var selected by remember(data) { mutableIntStateOf(data.points.lastIndex) }
    val safe = selected.coerceIn(0, data.points.lastIndex)

    SoftCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Daily rhythm", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
                Text("Tap a pill to look closer", fontSize = 12.sp, color = HmSoft)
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
// STREAK: current vs best, as a filling bar
// ==========================================
@Composable
private fun StreakCard(streak: Int, best: Int) {
    var shown by remember(streak, best) { mutableStateOf(false) }
    LaunchedEffect(streak, best) { shown = true }
    val target = if (best <= 0) 0f else (streak.toFloat() / best).coerceIn(0f, 1f)
    val fill by animateFloatAsState(
        if (shown) target else 0f, tween(900, easing = FastOutSlowInEasing), label = "streak"
    )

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
        Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)).background(HmTint)) {
            Box(
                Modifier
                    .fillMaxWidth(fill)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(HmAmber)
            )
        }
    }
}

// ==========================================
// MEDICINES: one animated bar per medicine
// ==========================================
@Composable
private fun MedicinesCard(medicines: List<MedicineAdherence>) {
    SoftCard {
        Text("By medicine", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
        Spacer(Modifier.height(4.dp))
        medicines.forEachIndexed { index, medicine ->
            MedicineRow(medicine, index)
        }
    }
}

@Composable
private fun MedicineRow(medicine: MedicineAdherence, index: Int) {
    val pct = medicine.percent
    val warn = pct < 70
    val color = if (warn) HmAmber else HmTeal

    var shown by remember(medicine) { mutableStateOf(false) }
    LaunchedEffect(medicine) { shown = true }
    val fill by animateFloatAsState(
        if (shown) pct / 100f else 0f,
        tween(800, delayMillis = index * 100, easing = FastOutSlowInEasing),
        label = "bar"
    )

    Column(Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(medicine.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = HmDeep)
                Text("${medicine.taken} of ${medicine.total} doses", fontSize = 12.sp, color = HmSoft)
            }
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
        Spacer(Modifier.height(9.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)).background(HmTint)) {
            Box(
                Modifier
                    .fillMaxWidth(fill)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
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
// PREVIEW
// ==========================================
@Preview(showBackground = true, showSystemUi = true, name = "Health Reports")
@Composable
private fun HealthReportScreenPreview() {
    HealthReportScreenContent(onBackClick = {})
}