package com.example.madicare.UI.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import com.example.madicare.util.ProfileImage
import com.example.madicare.util.safePainterResource
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class HomeColors(
    val background: Color, val surface: Color, val textPrimary: Color,
    val textSecondary: Color, val primary: Color, val line: Color,
    val cards: List<Color>
)

private val LightHomeColors = with(LightAddColors) {
    HomeColors(background, surface, textPrimary, textSecondary, primary, line, listOf(tintBg, heroBg, yellowBg))
}
private val DarkHomeColors = with(DarkAddColors) {
    HomeColors(background, surface, textPrimary, textSecondary, primary, line, listOf(tintBg, heroBg, yellowBg))
}

private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 0..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
}

@Composable
fun MedicineAppScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onScheduleClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onSettingClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeScreenContent(
        uiState = uiState,
        onMarkAsTaken = viewModel::markAsTaken,
        onScheduleClick = onScheduleClick,
        onDateSelected = viewModel::selectDate,
        onItemClick = onItemClick,
        onsetting = onSettingClick,
        onProfileClick = onProfileClick
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onMarkAsTaken: (String) -> Unit = {},
    onScheduleClick: () -> Unit = {},
    onDateSelected: (Date) -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onsetting: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val colors = if (isSystemInDarkTheme()) DarkHomeColors else LightHomeColors
    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize().background(colors.background), Alignment.Center) {
            CircularProgressIndicator(color = colors.primary)
        }
        return
    }

    var filter by rememberSaveable { mutableStateOf("All") }
    val visible = uiState.schedule.filter {
        when (filter) {
            "To take" -> it.status != MedicineStatus.TAKEN
            "Taken" -> it.status == MedicineStatus.TAKEN
            else -> true
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 40.dp)
    ) {
        TopBar(colors, uiState, onScheduleClick, onProfileClick)
        Spacer(Modifier.height(8.dp))

        Column(Modifier.padding(horizontal = 24.dp)) {
            Text(
                if (uiState.isToday) "Today's reminders" else "Medicines",
                fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (uiState.isToday) SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
                else uiState.dateString,
                fontSize = 14.sp, color = colors.textSecondary
            )
        }
        Spacer(Modifier.height(20.dp))
        WeekCalendar(uiState.weekDays, colors, onDateSelected)
        Spacer(Modifier.height(24.dp))

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Time", Modifier.width(77.dp), fontSize = 14.sp, color = colors.textSecondary)
            Text("Medication", Modifier.weight(1f), fontSize = 14.sp, color = colors.textSecondary)
            FilterMenu(filter, colors) { filter = it }
        }
        Spacer(Modifier.height(16.dp))

        if (visible.isEmpty()) {
            EmptyState(colors)
        } else {
            visible.forEachIndexed { index, medicine ->
                key(medicine.id) {
                    TimelineItem(
                        medicine, colors.cards[index % 3], colors,
                        onTake = { onMarkAsTaken(medicine.id) },
                        onDetails = { onItemClick(medicine.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBar(colors: HomeColors, uiState: HomeUiState, onAdd: () -> Unit, onProfile: () -> Unit) {
    val count = uiState.totalMedicines
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileImage(
            photoUrl = uiState.profilePhotoUrl,
            photoRes = uiState.profilePhotoRes,
            contentDescription = "Profile",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(1.dp, colors.line, CircleShape)
                .clickable(onClick = onProfile),
            contentScale = ContentScale.Crop
        )
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(greeting(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(
                "$count ${if (count == 1) "medicine" else "medicines"} scheduled",
                fontSize = 14.sp, color = colors.textSecondary
            )
        }
        FilledIconButton(
            onClick = onAdd,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = colors.primary, contentColor = Color.White
            )
        ) { Icon(Icons.Default.Add, "Add medicine") }
    }
}

@Composable
private fun WeekCalendar(days: List<DayModel>, colors: HomeColors, onSelect: (Date) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp)) {
        days.forEach { day ->
            val text = if (day.isSelected) Color.White else colors.textSecondary
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (day.isSelected) colors.primary else Color.Transparent)
                    .clickable { onSelect(day.date) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(day.dayName, fontSize = 12.sp, color = text)
                Spacer(Modifier.height(4.dp))
                Text(day.dayNumber, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = text)
            }
        }
    }
}

@Composable
private fun FilterMenu(selected: String, colors: HomeColors, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surface)
                .clickable { open = true }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(selected, fontSize = 14.sp, color = colors.textPrimary)
            Icon(Icons.Default.KeyboardArrowDown, "Filter", Modifier.size(16.dp), colors.textPrimary)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            listOf("All", "To take", "Taken").forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); open = false })
            }
        }
    }
}

@Composable
private fun TimelineItem(
    medicine: Medicine,
    cardColor: Color,
    colors: HomeColors,
    onTake: () -> Unit,
    onDetails: () -> Unit
) {
    val taken = medicine.status == MedicineStatus.TAKEN
    val next = medicine.status == MedicineStatus.NEXT
    var expanded by remember { mutableStateOf(next) }

    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(IntrinsicSize.Min)) {
        Text(
            medicine.time, Modifier.width(60.dp).padding(top = 16.dp),
            fontSize = 13.sp, color = colors.textSecondary
        )
        Box(Modifier.width(1.dp).fillMaxHeight().background(colors.line))
        Box(Modifier.weight(1f).padding(start = 16.dp, bottom = 16.dp)) {
            SwipeToTake(next, onTake) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardColor)
                        .clickable { expanded = !expanded }
                        .animateContentSize()
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                medicine.name, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                color = if (taken) colors.textSecondary else colors.textPrimary,
                                textDecoration = if (taken) TextDecoration.LineThrough else null
                            )
                            Text(medicine.dosage, fontSize = 14.sp, color = colors.textSecondary)
                        }
                        Image(
                            safePainterResource(id = medicine.bottleDrawable, fallbackId = R.drawable.bluebotttle),
                            "Medicine bottle", Modifier.size(36.dp)
                        )
                    }
                    if (expanded) {
                        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = colors.line)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onTake,
                                enabled = next,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = Color.White)
                            ) {
                                Text(
                                    when (medicine.status) {
                                        MedicineStatus.TAKEN -> "Taken"
                                        MedicineStatus.MISSED -> "Missed"
                                        MedicineStatus.NEXT -> "Take"
                                        else -> "Upcoming"
                                    }
                                )
                            }
                            OutlinedButton(onClick = onDetails, modifier = Modifier.weight(1f)) {
                                Text("Details", color = colors.textPrimary)
                            }
                        }
                        if (next) {
                            Text(
                                "Swipe left to mark as taken",
                                Modifier.fillMaxWidth().padding(top = 8.dp),
                                fontSize = 12.sp, color = colors.textSecondary, textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToTake(enabled: Boolean, onTake: () -> Unit, content: @Composable () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val currentOnTake by rememberUpdatedState(onTake)
    var offset by remember { mutableFloatStateOf(0f) }

    Box {
        if (offset < 0f) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF267A5B))
                    .padding(end = 24.dp),
                Alignment.CenterEnd
            ) { Icon(Icons.Default.Check, "Take", tint = Color.White) }
        }
        Box(
            Modifier
                .offset { IntOffset(offset.roundToInt(), 0) }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offset <= -size.width * 0.4f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                currentOnTake()
                            }
                            offset = 0f
                        },
                        onDragCancel = { offset = 0f }
                    ) { change, amount ->
                        change.consume()
                        offset = (offset + amount).coerceIn(-size.width * 0.5f, 0f)
                    }
                }
        ) { content() }
    }
}

@Composable
private fun EmptyState(colors: HomeColors) {
    Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.glossymedicinebottleandcalendaricon), null, Modifier.size(180.dp))
        Spacer(Modifier.height(16.dp))
        Text("No medicines to show", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        Text(
            "Change the filter or tap + to add one.",
            fontSize = 14.sp, color = colors.textSecondary, textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                isLoading = false,
                isToday = true,
                totalMedicines = 1,
                weekDays = listOf(
                    DayModel("Thu", "17", "Dec 17", Date(), false),
                    DayModel("Fri", "18", "Dec 18", Date(), true)
                ),
                schedule = listOf(Medicine("1", "Roaccutane 30mg", "1 capsule", "8:00 AM", MedicineStatus.NEXT))
            )
        )
    }
}