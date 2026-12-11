package com.example.madicare.UI.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import com.example.madicare.util.safePainterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.madicare.Data.DayModel
import com.example.madicare.Data.HomeUiState
import com.example.madicare.Data.Medicine
import com.example.madicare.Ennum.MedicineStatus
import com.example.madicare.R
import com.example.madicare.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

// ==========================================
// LOOK: soft mist background, pale blue-teal tints,
// one deep teal for weight, one warm amber for "now",
// and a clear green for the "take it" swipe action.
// ==========================================
private val HmMist = HomeMist
private val HmTint = HomeTint
private val HmTintDeep = HomeTintDeep
val HmDeep = HomeDeep
private val HmTeal = HomeTeal
private val HmAmber = HomeAmber
private val HmAmberText = HomeAmberText
private val HmSoft = HmDeep.copy(alpha = 0.58f)
private val HmGreen = Color(0xFF2FB457)

private enum class DoseFilter(val label: String) {
    ALL("All"),
    PENDING("To take"),
    TAKEN("Taken")
}

// ==========================================
// SMALL HELPERS
// ==========================================

/** Springy press feedback: shrinks slightly while held, then pops back. */
private fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "press"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

/** Fades and slides content in, delayed by [index] so items arrive one after another. */
@Composable
private fun Staggered(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(420, delayMillis = index * 70)) +
                slideInVertically(tween(420, delayMillis = index * 70)) { it / 4 }
    ) { content() }
}

/** Two capsules that bob and tilt gently, drawn with Canvas (no image assets needed). */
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
                clipRect(left = center.x) {
                    drawRoundRect(right, topLeft, Size(w, h), radius)
                }
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(topLeft.x + h * 0.25f, topLeft.y + h * 0.16f),
                    size = Size(w * 0.46f, h * 0.13f),
                    cornerRadius = CornerRadius(h * 0.065f)
                )
            }
        }
        capsule(
            center = Offset(size.width * 0.58f, size.height * 0.32f + bob),
            w = size.width * 0.62f, h = size.width * 0.27f,
            deg = -28f + tilt,
            left = Color(0xFFF6F2EA), right = HmAmber
        )
        capsule(
            center = Offset(size.width * 0.42f, size.height * 0.74f - bob),
            w = size.width * 0.5f, h = size.width * 0.22f,
            deg = 24f - tilt,
            left = HmTint, right = Color(0xFF6FB3B8)
        )
    }
}

/** A live clock that refreshes every 15 seconds, e.g. "9:41 am". */
@Composable
private fun LiveClock() {
    val format = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    Text(
        format.format(now).lowercase(Locale.getDefault()),
        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep
    )
}

// ==========================================
// ENTRY POINT (unchanged)
// ==========================================
@Composable
fun MedicineAppScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onScheduleClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onSettingClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeScreenContent(
        uiState = uiState,
        onMarkAsTaken = viewModel::markAsTaken,
        onScheduleClick = onScheduleClick,
        onDateSelected = viewModel::selectDate,
        onItemClick = onItemClick,
        onsetting = onSettingClick
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onMarkAsTaken: (String) -> Unit = {},
    onScheduleClick: () -> Unit = {},
    onDateSelected: (Date) -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onsetting: () -> Unit = {}
) {
    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize().background(HmMist), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = HmDeep)
        }
        return
    }

    val scroll = rememberScrollState()
    var filterIndex by rememberSaveable { mutableStateOf(0) }
    val filter = DoseFilter.values()[filterIndex]
    val fabExpanded by remember { derivedStateOf { scroll.value < 60 } }

    val pendingCount = uiState.schedule.count { it.status != MedicineStatus.TAKEN }
    val takenCount = uiState.schedule.count { it.status == MedicineStatus.TAKEN }
    val visibleSchedule = when (filter) {
        DoseFilter.ALL -> uiState.schedule
        DoseFilter.PENDING -> uiState.schedule.filter { it.status != MedicineStatus.TAKEN }
        DoseFilter.TAKEN -> uiState.schedule.filter { it.status == MedicineStatus.TAKEN }
    }

    val selectedDate = uiState.weekDays.firstOrNull { it.isSelected }?.date ?: Date()
    val monthLabel = remember(selectedDate) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(selectedDate)
    }

    Box(Modifier.fillMaxSize().background(HmMist)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 130.dp)
        ) {
            TopBar(
                onsetting = onsetting,
                subtitle = pillsSubtitle(uiState.totalMedicines, uiState.isToday),
                hasPending = pendingCount > 0,
                profilePhotoRes = uiState.profilePhotoRes
            )

            Spacer(Modifier.height(22.dp))
            DateRow(
                monthLabel = monthLabel,
                isToday = uiState.isToday,
                onBackToToday = { onDateSelected(Date()) }
            )

            Spacer(Modifier.height(14.dp))
            WeekCalendar(uiState.weekDays) { day -> onDateSelected(day.date) }

            Spacer(Modifier.height(22.dp))
            HeroCard(
                taken = uiState.medicinesTaken,
                total = uiState.totalMedicines,
                nextTime = uiState.nextTime
            )

            Spacer(Modifier.height(28.dp))
            ScheduleHeader(uiState.totalMedicines, uiState.isToday)

            if (uiState.schedule.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                FilterRow(
                    selected = filter,
                    counts = mapOf(
                        DoseFilter.ALL to uiState.schedule.size,
                        DoseFilter.PENDING to pendingCount,
                        DoseFilter.TAKEN to takenCount
                    ),
                    onSelect = { filterIndex = it.ordinal }
                )
            }
            Spacer(Modifier.height(14.dp))

            if (uiState.schedule.isEmpty()) {
                EmptyState()
            } else if (visibleSchedule.isEmpty()) {
                FilterEmptyHint(filter)
            } else {
                Column(Modifier.animateContentSize()) {
                    visibleSchedule.forEachIndexed { index, medicine ->
                        key(medicine.id) {
                            Staggered(index) {
                                ScheduleItem(
                                    medicine = medicine,
                                    onMarkAsTaken = onMarkAsTaken,
                                    onItemClick = { onItemClick(medicine.id) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }

        // Soft fade so rows don't collide with the button
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(100.dp)
                .background(Brush.verticalGradient(listOf(HmMist.copy(alpha = 0f), HmMist)))
        )

        // Extended on top, collapses to a round "+" once you scroll.
        // Remove this block if your bottom navigation already has an add button.
        AddFab(
            expanded = fabExpanded,
            onClick = onScheduleClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 20.dp)
        )
    }
}

private fun pillsSubtitle(total: Int, isToday: Boolean): String = when {
    total == 0 -> "No pills scheduled"
    isToday -> if (total == 1) "Today you take 1 pill" else "Today you take $total pills"
    else -> if (total == 1) "1 pill on this day" else "$total pills on this day"
}

// ==========================================
// TOP BAR
// ==========================================
@Composable
fun TopBar(
    onsetting: () -> Unit = {},
    subtitle: String = "Madicare",
    hasPending: Boolean = true,
    profilePhotoRes: Int = R.drawable.google
) {
    val hello = remember { greeting() }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8F5E9))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = safePainterResource(profilePhotoRes, R.drawable.google),
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.width(12.dp))
            Column {
                Text(hello, fontSize = 13.sp, color = HmSoft)
                Text(
                    subtitle,
                    fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep,
                    maxLines = 1
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CircleButton(onClick = {}, badge = hasPending) {
                Icon(Icons.Outlined.Notifications, "Notifications", tint = HmDeep, modifier = Modifier.size(22.dp))
            }

        }
    }
}

@Composable
private fun CircleButton(onClick: () -> Unit, badge: Boolean = false, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .bounceClick(onClick)
            .shadow(
                6.dp, CircleShape,
                ambientColor = HmDeep.copy(alpha = 0.12f), spotColor = HmDeep.copy(alpha = 0.2f)
            )
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        content()
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(HmAmber)
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

// ==========================================
// DATE ROW: month + live clock, and a quick way back to today
// ==========================================
@Composable
private fun DateRow(monthLabel: String, isToday: Boolean, onBackToToday: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                monthLabel,
                fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep
            )
            Spacer(Modifier.width(10.dp))
            AnimatedVisibility(visible = isToday, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(HmDeep)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(HmAmber))
                    Spacer(Modifier.width(6.dp))
                    Text("Today", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Clock when on today; "Back to today" chip when browsing another day.
        if (isToday) {
            LiveClock()
        } else {
            Row(
                Modifier
                    .bounceClick {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackToToday()
                    }
                    .clip(RoundedCornerShape(50))
                    .background(HmAmber.copy(alpha = 0.28f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Schedule, null, tint = HmAmberText, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Back to today", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HmAmberText)
            }
        }
    }
}

// ==========================================
// WEEK STRIP: tall pills; the chosen day springs taller
// ==========================================
@Composable
fun WeekCalendar(weekDays: List<DayModel>, onDayClick: (DayModel) -> Unit) {
    val haptic = LocalHapticFeedback.current
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        weekDays.forEach { day ->
            val selected = day.isSelected
            val height by animateDpAsState(
                targetValue = if (selected) 98.dp else 80.dp,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
                label = "dayHeight"
            )
            val bg by animateColorAsState(
                if (selected) HmDeep else Color.White, tween(250), label = "dayBg"
            )
            val shape = RoundedCornerShape(50)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(height)
                    .bounceClick {
                        if (!selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDayClick(day)
                    }
                    .clip(shape)
                    .background(bg)
                    .then(if (selected) Modifier else Modifier.border(1.dp, HmTintDeep, shape)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    day.dayName, fontSize = 11.sp, maxLines = 1,
                    color = if (selected) Color.White.copy(alpha = 0.7f) else HmSoft
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    day.dayNumber, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                    color = if (selected) Color.White else HmDeep
                )
                if (selected) {
                    Spacer(Modifier.height(7.dp))
                    Box(Modifier.size(6.dp).clip(CircleShape).background(HmAmber))
                }
            }
        }
    }
}

// ==========================================
// HERO: animated progress ring + next dose
// ==========================================
@Composable
private fun HeroCard(taken: Int, total: Int, nextTime: String) {
    val animatedTaken by animateIntAsState(taken, tween(900), label = "taken")
    val target = if (total > 0) (taken.toFloat() / total).coerceIn(0f, 1f) else 0f
    val progress by animateFloatAsState(target, tween(900, easing = FastOutSlowInEasing), label = "ring")
    val hasNext = nextTime.isNotBlank() && !nextTime.equals("None", ignoreCase = true)
    val allDone = total > 0 && taken >= total

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 12.dp))
            .background(HmDeep)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(100.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 12.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)
                drawArc(
                    color = Color.White.copy(alpha = 0.16f),
                    startAngle = -90f, sweepAngle = 360f, useCenter = false,
                    topLeft = topLeft, size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                if (progress > 0f) {
                    drawArc(
                        color = HmAmber,
                        startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                        topLeft = topLeft, size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "$animatedTaken",
                    fontSize = 30.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    "/$total",
                    fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        Spacer(Modifier.width(18.dp))

        Column(Modifier.weight(1f)) {
            Text("Daily progress", fontSize = 13.sp, color = Color.White.copy(alpha = 0.65f))
            Spacer(Modifier.height(2.dp))
            Text(
                when {
                    total == 0 -> "No doses planned"
                    allDone -> "All done. Nice work!"
                    else -> "${total - taken} left to take"
                },
                fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White
            )
            if (!allDone && hasNext) {
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Schedule, null, tint = HmAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Next at $nextTime", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

// ==========================================
// SCHEDULE
// ==========================================
@Composable
fun ScheduleHeader(total: Int, isToday: Boolean = true) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (isToday) "Today's medicines" else "Medicines",
            fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep
        )
        Text(
            if (total == 1) "1 dose" else "$total doses",
            fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HmDeep,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(HmTint)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/** Segmented control to focus on what's left, or what's already done. */
@Composable
private fun FilterRow(
    selected: DoseFilter,
    counts: Map<DoseFilter, Int>,
    onSelect: (DoseFilter) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(HmTint)
            .padding(4.dp)
    ) {
        DoseFilter.values().forEach { f ->
            val isSelected = f == selected
            val bg by animateColorAsState(
                if (isSelected) HmDeep else Color.Transparent, tween(250), label = "filterBg"
            )
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(bg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!isSelected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(f)
                    }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${f.label} ${counts[f] ?: 0}",
                    fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else HmSoft
                )
            }
        }
    }
}

@Composable
private fun FilterEmptyHint(filter: DoseFilter) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(HmTint)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (filter == DoseFilter.PENDING) "Everything is taken. Great job!" else "Nothing taken yet.",
            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = HmSoft, textAlign = TextAlign.Center
        )
    }
}

/**
 * Swipe a dose left to take it (green reveal + haptic), or tap it to open.
 * The "next" dose starts open and floats on a soft shadow;
 * taken doses are struck through and fade back.
 */
@Composable
fun ScheduleItem(
    medicine: Medicine,
    onMarkAsTaken: (String) -> Unit = {},
    onItemClick: (String) -> Unit = {}
) {
    val status = medicine.status
    val next = status == MedicineStatus.NEXT
    val taken = status == MedicineStatus.TAKEN
    var expanded by remember(medicine.id, status) { mutableStateOf(next) }
    val shape = RoundedCornerShape(28.dp)

    val container = when (status) {
        MedicineStatus.TAKEN -> HmTint.copy(alpha = 0.55f)
        MedicineStatus.NEXT -> Color.White
        MedicineStatus.UPCOMING -> HmTint
    }

    SwipeToTake(
        enabled = !taken,
        shape = shape,
        onTake = { onMarkAsTaken(medicine.id) }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .bounceClick { expanded = !expanded }
                .then(
                    if (next) Modifier.shadow(
                        16.dp, shape,
                        ambientColor = HmDeep.copy(alpha = 0.14f), spotColor = HmDeep.copy(alpha = 0.26f)
                    ) else Modifier
                )
                .clip(shape)
                .background(container)
                .then(if (next) Modifier.border(2.dp, HmAmber, shape) else Modifier)
                .animateContentSize(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(58.dp)) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(if (next) HmTint else Color.White.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = safePainterResource(id = medicine.bottleDrawable, fallbackId = R.drawable.bluebotttle),
                            contentDescription = "Pill bottle",
                            modifier = Modifier.size(38.dp).graphicsLayer { alpha = if (taken) 0.55f else 1f }
                        )
                    }
                    if (taken) {
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(HmTeal)
                                .border(2.dp, HmMist, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        medicine.name,
                        fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                        color = if (taken) HmDeep.copy(alpha = 0.5f) else HmDeep,
                        textDecoration = if (taken) TextDecoration.LineThrough else null
                    )
                    Text(medicine.dosage, fontSize = 13.sp, color = HmSoft)
                }

                Spacer(Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        medicine.time, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        color = if (status == MedicineStatus.UPCOMING) HmSoft else HmDeep
                    )
                    Spacer(Modifier.height(4.dp))
                    when (status) {
                        MedicineStatus.NEXT -> Text(
                            "Next", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HmAmberText,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(HmAmber.copy(alpha = 0.25f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                        MedicineStatus.TAKEN -> Text("Taken", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HmTeal)
                        MedicineStatus.UPCOMING -> Text("Upcoming", fontSize = 12.sp, color = HmSoft)
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(220)) + expandVertically(),
                exit = fadeOut(tween(120)) + shrinkVertically()
            ) {
                Column {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!taken) {
                            MarkTakenButton(Modifier.weight(1.4f)) { onMarkAsTaken(medicine.id) }
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(50.dp)
                                .bounceClick { onItemClick(medicine.id) }
                                .clip(RoundedCornerShape(50))
                                .border(1.5.dp, HmTintDeep, RoundedCornerShape(50)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Details", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HmDeep)
                        }
                    }
                    if (next) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Tip: swipe this card left to mark it as taken",
                            fontSize = 12.sp, color = HmSoft,
                            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Drag the content to the left to reveal a green "Take" action.
 * Release past ~40% of the width to confirm; otherwise it springs back.
 */
@Composable
private fun SwipeToTake(
    enabled: Boolean,
    shape: Shape,
    onTake: () -> Unit,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val currentOnTake by rememberUpdatedState(onTake)
    val offsetX = remember { Animatable(0f) }
    var widthPx by remember { mutableStateOf(0f) }
    var armed by remember { mutableStateOf(false) }

    val threshold = widthPx * 0.4f
    val progress = if (threshold > 0f) (-offsetX.value / threshold).coerceIn(0f, 1f) else 0f

    Box(Modifier.fillMaxWidth().onSizeChanged { widthPx = it.width.toFloat() }) {
        if (enabled && offsetX.value < 0f) {
            Row(
                Modifier
                    .matchParentSize()
                    .clip(shape)
                    .background(lerp(HmGreen.copy(alpha = 0.35f), HmGreen, progress))
                    .padding(end = 26.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        val s = 0.7f + 0.3f * progress
                        scaleX = s; scaleY = s; alpha = 0.4f + 0.6f * progress
                    }
                ) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Check, null, tint = HmGreen, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Take", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Box(
            Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { armed = false },
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value <= -(widthPx * 0.4f) && widthPx > 0f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    currentOnTake()
                                }
                                armed = false
                                offsetX.animateTo(
                                    0f,
                                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
                                )
                            }
                        },
                        onDragCancel = {
                            armed = false
                            scope.launch { offsetX.animateTo(0f) }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = (offsetX.value + dragAmount).coerceIn(-widthPx * 0.5f, 0f)
                            scope.launch { offsetX.snapTo(next) }
                            val nowArmed = next <= -(widthPx * 0.4f)
                            if (nowArmed != armed) {
                                armed = nowArmed
                                if (nowArmed) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

@Composable
private fun MarkTakenButton(modifier: Modifier, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    var done by remember { mutableStateOf(false) }
    val bg by animateColorAsState(if (done) HmTeal else HmDeep, tween(300), label = "markBg")

    Row(
        modifier
            .height(50.dp)
            .bounceClick {
                if (!done) {
                    done = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            }
            .clip(RoundedCornerShape(50))
            .background(bg),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedVisibility(visible = done, enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn()) {
            Row {
                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
        }
        Text(
            if (done) "Taken" else "Mark as taken",
            fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White
        )
    }
}

// ==========================================
// EMPTY STATE
// ==========================================
@Composable
private fun EmptyState() {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 12.dp))
            .background(HmTint)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FloatingPills(Modifier.size(width = 150.dp, height = 130.dp))
        Spacer(Modifier.height(10.dp))
        Text("Nothing scheduled yet", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "Tap + to add your first medicine.",
            fontSize = 14.sp, color = HmSoft, textAlign = TextAlign.Center
        )
    }
}

// ==========================================
// FLOATING ADD BUTTON (extends when at top, collapses on scroll)
// ==========================================
@Composable
private fun AddFab(expanded: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .bounceClick(onClick)
            .shadow(
                18.dp, RoundedCornerShape(50),
                ambientColor = HmDeep.copy(alpha = 0.2f), spotColor = HmDeep.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(50))
            .background(HmDeep)
            .animateContentSize(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow))
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(46.dp).clip(CircleShape).background(HmAmber),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, "Add medicine", tint = HmDeep, modifier = Modifier.size(26.dp))
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Text(
                "Add medicine",
                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White,
                maxLines = 1,
                modifier = Modifier.padding(start = 10.dp, end = 16.dp)
            )
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================
@Preview(showBackground = true, device = "id:pixel_5", name = "Home Screen - Loaded")
@Composable
fun PreviewMedicineAppScreen() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                dateString = "Sun, Mar 16, 2025",
                isToday = true,
                medicinesTaken = 1,
                totalMedicines = 3,
                nextTime = "12:00 PM",
                weekDays = listOf(
                    DayModel("Sun", "16", "Sun, Mar 16, 2025", Date(), true),
                    DayModel("Mon", "17", "Mon, Mar 17, 2025", Date(), false),
                    DayModel("Tue", "18", "Tue, Mar 18, 2025", Date(), false),
                    DayModel("Wed", "19", "Wed, Mar 19, 2025", Date(), false),
                    DayModel("Thu", "20", "Thu, Mar 20, 2025", Date(), false),
                    DayModel("Fri", "21", "Fri, Mar 21, 2025", Date(), false),
                    DayModel("Sat", "22", "Sat, Mar 22, 2025", Date(), false)
                ),
                schedule = listOf(
                    Medicine("1", "My Medication 01", "1 Tablet • Daily", "7:00 AM", MedicineStatus.TAKEN),
                    Medicine("2", "My Medication 01", "1 Tablet • Daily", "12:00 PM", MedicineStatus.NEXT),
                    Medicine("3", "My Medication 01", "1 Tablet • Daily", "6:00 PM", MedicineStatus.UPCOMING)
                )
            )
        )
    }
}

@Preview(showBackground = true, device = "id:pixel_5", name = "Home Screen - Empty")
@Composable
fun PreviewHomeScreenEmpty() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                dateString = "Sun, Mar 16, 2025",
                isToday = true,
                medicinesTaken = 0,
                totalMedicines = 0,
                nextTime = "None",
                weekDays = listOf(
                    DayModel("Sun", "16", "Sun, Mar 16, 2025", Date(), true),
                    DayModel("Mon", "17", "Mon, Mar 17, 2025", Date(), false),
                    DayModel("Tue", "18", "Tue, Mar 18, 2025", Date(), false),
                    DayModel("Wed", "19", "Wed, Mar 19, 2025", Date(), false),
                    DayModel("Thu", "20", "Thu, Mar 20, 2025", Date(), false),
                    DayModel("Fri", "21", "Fri, Mar 21, 2025", Date(), false),
                    DayModel("Sat", "22", "Sat, Mar 22, 2025", Date(), false)
                ),
                schedule = emptyList()
            )
        )
    }
}