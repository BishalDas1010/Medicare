package com.example.madicare.UI.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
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
import com.example.madicare.util.safePainterResource
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

// ==========================================
// 1. LOCAL COLORS (Light & Dark Mode)
// ==========================================
private data class HomeColors(
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val calendarSelectedBg: Color,
    val calendarSelectedText: Color,
    val calendarUnselectedText: Color,
    val cardBlueBg: Color,
    val cardBlueIcon: Color,
    val cardGreenBg: Color,
    val cardGreenIcon: Color,
    val cardOrangeBg: Color,
    val cardOrangeIcon: Color,
    val lineColor: Color
)

private val LightHomeColors = HomeColors(
    background = LightAddColors.background,
    surface = LightAddColors.surface,
    textPrimary = LightAddColors.textPrimary,
    textSecondary = LightAddColors.textSecondary,
    primary = LightAddColors.primary,
    calendarSelectedBg = LightAddColors.primary,
    calendarSelectedText = Color.White,
    calendarUnselectedText = LightAddColors.textSecondary,
    cardBlueBg = LightAddColors.tintBg,
    cardBlueIcon = LightAddColors.tintIcon,
    cardGreenBg = LightAddColors.heroBg,
    cardGreenIcon = LightAddColors.tintIcon,
    cardOrangeBg = LightAddColors.yellowBg,
    cardOrangeIcon = LightAddColors.yellow,
    lineColor = LightAddColors.line
)

private val DarkHomeColors = HomeColors(
    background = DarkAddColors.background,
    surface = DarkAddColors.surface,
    textPrimary = DarkAddColors.textPrimary,
    textSecondary = DarkAddColors.textSecondary,
    primary = DarkAddColors.primary,
    calendarSelectedBg = DarkAddColors.primary,
    calendarSelectedText = Color.White,
    calendarUnselectedText = DarkAddColors.textSecondary,
    cardBlueBg = DarkAddColors.tintBg,
    cardBlueIcon = DarkAddColors.tintIcon,
    cardGreenBg = DarkAddColors.heroBg,
    cardGreenIcon = DarkAddColors.tintIcon,
    cardOrangeBg = DarkAddColors.yellowBg,
    cardOrangeIcon = DarkAddColors.yellow,
    lineColor = DarkAddColors.line
)

// ==========================================
// HELPERS
// ==========================================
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
        hour < 12 -> "GoodMorning"
        hour < 17 -> "GoodAfternoon"
        else -> "GoodEvening"
    }
}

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

// ==========================================
// ENTRY POINTS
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
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val colors = if (isDark) DarkHomeColors else LightHomeColors

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = colors.primary)
        }
        return
    }

    val scroll = rememberScrollState()

    // Filter State
    var filterIndex by rememberSaveable { mutableStateOf(0) }
    val filterOptions = listOf("all", "to take", "taken")
    val currentFilter = filterOptions[filterIndex]
    var showFilterMenu by remember { mutableStateOf(false) }

    val visibleSchedule = when (currentFilter) {
        "to take" -> uiState.schedule.filter { it.status != MedicineStatus.TAKEN }
        "taken" -> uiState.schedule.filter { it.status == MedicineStatus.TAKEN }
        else -> uiState.schedule
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(bottom = 40.dp)
        ) {
            // 1. Top Bar
            TopBar(
                colors = colors,
                totalMedicines = uiState.totalMedicines,
                profilePhotoRes = uiState.profilePhotoRes,
                onAddClick = onScheduleClick
            )

            Spacer(Modifier.height(10.dp))

            // 2. Date Title
            Column(Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = if (uiState.isToday) SimpleDateFormat("MMMM d", Locale.getDefault()).format(Date()) else uiState.dateString,
                    fontSize = 16.sp,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (uiState.isToday) "Today reminders" else "Medicines",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            Spacer(Modifier.height(24.dp))

            // 3. Week Calendar
            WeekCalendar(
                weekDays = uiState.weekDays,
                colors = colors,
                onDayClick = { onDateSelected(it.date) }
            )

            Spacer(Modifier.height(24.dp))

            // 4. Schedule Header & Filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Time", fontSize = 13.sp, color = colors.textSecondary, modifier = Modifier.width(60.dp))
                Text("Medication", fontSize = 13.sp, color = colors.textSecondary, modifier = Modifier.weight(1f))

                // Filter Dropdown
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surface)
                            .clickable { showFilterMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(currentFilter, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Filter", tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(
                        expanded = showFilterMenu,
                        onDismissRequest = { showFilterMenu = false },
                        modifier = Modifier.background(colors.surface)
                    ) {
                        filterOptions.forEachIndexed { index, option ->
                            DropdownMenuItem(
                                text = { Text(option, color = colors.textPrimary) },
                                onClick = {
                                    filterIndex = index
                                    showFilterMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))


            // 5. Timeline List
            if (visibleSchedule.isEmpty()) {
                EmptyState(colors)
            } else {



                Column(Modifier.padding(horizontal = 24.dp)) {
                    visibleSchedule.forEachIndexed { index, medicine ->
                        key(medicine.id) {
                            Staggered(index) {
                                TimelineItem(
                                    medicine = medicine,
                                    index = index,
                                    colors = colors,
                                    onMarkAsTaken = onMarkAsTaken,
                                    onItemClick = { onItemClick(medicine.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// UI COMPONENTS
// ==========================================


@Composable
private fun TopBar(
    colors: HomeColors,
    totalMedicines: Int,
    profilePhotoRes: Int,
    onAddClick: () -> Unit
) {
    val hello = remember { greeting() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Left circular Add button
//        Box(
//            modifier = Modifier
//                .size(42.dp)
//                .clip(CircleShape)
//                .border(1.dp, colors.lineColor, CircleShape)
//                .clickable { onAddClick() },
//            contentAlignment = Alignment.Center
//        ) {
////            Icon(
////                imageVector = Icons.Default.Add,
////                contentDescription = "Add Medicine",
////                tint = colors.textPrimary,
////                modifier = Modifier.size(23.dp)
////            )
//        }

        // Center greeting
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = hello,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = "Check your medication",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = if (totalMedicines == 1)
                    "Today you have 1 pill"
                else
                    "Today you have $totalMedicines pills",
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }

        // Right profile picture
        Image(
            painter = safePainterResource(
                profilePhotoRes,
                R.drawable.user
            ),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(1.dp, colors.lineColor, CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun WeekCalendar(
    weekDays: List<DayModel>,
    colors: HomeColors,
    onDayClick: (DayModel) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        weekDays.forEach { day ->
            val selected = day.isSelected
            val bg by animateColorAsState(
                if (selected) colors.calendarSelectedBg else Color.Transparent,
                tween(250), label = "dayBg"
            )
            val txtColor by animateColorAsState(
                if (selected) colors.calendarSelectedText else colors.calendarUnselectedText,
                tween(250), label = "dayTxt"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .clickable {
                        if (!selected) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDayClick(day)
                    }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(day.dayName, fontSize = 11.sp, color = if (selected) Color.White.copy(alpha = 0.8f) else colors.textSecondary)
                Spacer(Modifier.height(4.dp))
                Text(day.dayNumber, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = txtColor)
            }
        }
    }
}

@Composable
private fun TimelineItem(
    medicine: Medicine,
    index: Int,
    colors: HomeColors,
    onMarkAsTaken: (String) -> Unit,
    onItemClick: () -> Unit
) {
    val taken = medicine.status == MedicineStatus.TAKEN
    val next = medicine.status == MedicineStatus.NEXT
    var expanded by remember(medicine.id) { mutableStateOf(next) }

    // Define the round corner shape here
    val shape = RoundedCornerShape(16.dp)

    // Determine Card Background based on index
    val bgColor = when (index % 3) {
        0 -> colors.cardBlueBg
        1 -> colors.cardGreenBg
        else -> colors.cardOrangeBg
    }



    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Left Column: Time
        Box(
            modifier = Modifier
                .width(60.dp)
                .fillMaxHeight()
                .padding(top = 16.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Text(
                text = medicine.time,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                lineHeight = 16.sp
            )
        }

        // Middle Column: Continuous Line
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(colors.lineColor)
        )

        // Right Column: Card Content
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp, bottom = 16.dp)
        ) {
            SwipeToTake(
                enabled = !taken,
                shape = shape,
                onTake = { onMarkAsTaken(medicine.id) }
            ) {
                // --- WRAPPED IN A BOX WITH ROUNDED CORNERS ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape) // Clips the background and ripple effect to the rounded corners
                        .background(bgColor)
                        .clickable { expanded = !expanded }
                ) {
                    Column(
                        modifier = Modifier
                            .animateContentSize(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow))
                            .padding(16.dp)
                    ) {
                        // Top Row (Always Visible)
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = medicine.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (taken) colors.textSecondary else colors.textPrimary,
                                    textDecoration = if (taken) TextDecoration.LineThrough else null
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = medicine.dosage,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Icon Box (User selected bottle from DB)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = safePainterResource(id = medicine.bottleDrawable, fallbackId = R.drawable.bluebotttle),
                                    contentDescription = "Medicine Bottle",
                                    modifier = Modifier.size(32.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        // Expandable Action Area
                        AnimatedVisibility(
                            visible = expanded,
                            enter = fadeIn(tween(220)) + expandVertically(),
                            exit = fadeOut(tween(120)) + shrinkVertically()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = colors.lineColor.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (!taken) {
                                        Button(
                                            onClick = { onMarkAsTaken(medicine.id) },
                                            modifier = Modifier
                                                .weight(1.4f)
                                                .height(40.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = Color.White)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Take", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onItemClick() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp),
                                        border = BorderStroke(1.dp, colors.lineColor),
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary)
                                    ) {
                                        Text("Details", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (next) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "Tip: swipe card left to mark as taken",
                                        fontSize = 11.sp, color = colors.textSecondary,
                                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(colors: HomeColors) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painter = painterResource(R.drawable.glossymedicinebottleandcalendaricon),

            contentDescription = null, modifier = Modifier.size(180.dp))
        Spacer(Modifier.height(16.dp))
        Text("No medicines scheduled", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        Spacer(Modifier.height(8.dp))
        Text("Tap the + button above to add your first medicine.", fontSize = 14.sp, color = colors.textSecondary, textAlign = TextAlign.Center)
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
                    .background(lerp(Color(0xFF2FB457).copy(alpha = 0.35f), Color(0xFF2FB457), progress))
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
                        Icon(Icons.Filled.Check, null, tint = Color(0xFF2FB457), modifier = Modifier.size(20.dp))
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
                                    onTake()
                                }
                                armed = false
                                offsetX.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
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

// ==========================================
// PREVIEWS
// ==========================================
@Preview(showBackground = true, name = "Home Screen - Light")
@Composable
fun PreviewHomeScreenLight() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                dateString = "January 3",
                isToday = true,
                medicinesTaken = 1,
                totalMedicines = 4,
                nextTime = "12:00 PM",
                weekDays = listOf(
                    DayModel("Sun", "1", "Jan 1", Date(), false),
                    DayModel("Mon", "2", "Jan 2", Date(), false),
                    DayModel("Tue", "3", "Jan 3", Date(), true),
                    DayModel("Wed", "4", "Jan 4", Date(), false),
                    DayModel("Thu", "5", "Jan 5", Date(), false),
                    DayModel("Fri", "6", "Jan 6", Date(), false),
                    DayModel("Sat", "7", "Jan 7", Date(), false)
                ),
                schedule = listOf(
                    Medicine("1", "Caril-35mg", "2 tablets", "7:00 AM", MedicineStatus.TAKEN),
                    Medicine("2", "Roaccutane 30mg", "1 capsule", "8:30 AM", MedicineStatus.NEXT),
                    Medicine("3", "CardioActive 20ml", "20 drops", "12:00 PM", MedicineStatus.UPCOMING),
                    Medicine("4", "Caril 35mg", "2 tablets", "6:00 PM", MedicineStatus.UPCOMING)
                )
            )
        )
    }
}

@Preview(showBackground = true, name = "Home Screen - Dark", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewHomeScreenDark() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                dateString = "January 3",
                isToday = true,
                medicinesTaken = 1,
                totalMedicines = 4,
                nextTime = "12:00 PM",
                weekDays = listOf(
                    DayModel("Sun", "1", "Jan 1", Date(), false),
                    DayModel("Mon", "2", "Jan 2", Date(), false),
                    DayModel("Tue", "3", "Jan 3", Date(), true),
                    DayModel("Wed", "4", "Jan 4", Date(), false),
                    DayModel("Thu", "5", "Jan 5", Date(), false),
                    DayModel("Fri", "6", "Jan 6", Date(), false),
                    DayModel("Sat", "7", "Jan 7", Date(), false)
                ),
                schedule = listOf(
                    Medicine("1", "Caril-35mg", "2 tablets", "7:00 AM", MedicineStatus.TAKEN),
                    Medicine("2", "Roaccutane 30mg", "1 capsule", "8:30 AM", MedicineStatus.NEXT),
                    Medicine("3", "CardioActive 20ml", "20 drops", "12:00 PM", MedicineStatus.UPCOMING),
                    Medicine("4", "Caril 35mg", "2 tablets", "6:00 PM", MedicineStatus.UPCOMING)
                )
            )
        )
    }
}

@Preview(showBackground = true, name = "Home Screen - Dark")
@Composable
fun PreviewHomeScreenDarkk() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                dateString = "January 3",
                isToday = true,
                medicinesTaken = 1,
                totalMedicines = 4,
                nextTime = "12:00 PM",
            )
        )
    }
}