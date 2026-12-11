package com.example.madicare.UI.Medicines.madicine_ADD

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import com.example.madicare.util.safePainterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.madicare.R

import com.example.madicare.ui.theme.*

// ==========================================
// COLORS (same palette as the Home screen)
// ==========================================
private val AmMist = HomeMist
private val AmTint = HomeTint
private val AmTintDeep = HomeTintDeep
private val AmDeep = HomeDeep
private val AmAmber = HomeAmber
private val AmSoft = HomeDeep.copy(alpha = 0.58f)

private val CardShape = RoundedCornerShape(28.dp)
private val FieldShape = RoundedCornerShape(18.dp)
private val HeroShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 12.dp)

val TabletColorOptions = listOf(
    0xFFFFFFFF, // White
    0xFFFF8A80, // Pink
    0xFFFFA500, // Orange
    0xFFFFD54F, // Yellow
    0xFF64B5F6, // Blue
    0xFFBA68C8  // Purple
)

val MedicineIllustrations = listOf(
    R.drawable.bluebotttle,
    R.drawable.bottle_orange,
    R.drawable.bottle_yello,
    R.drawable.buttle_blur,
    R.drawable.buttle_pink,
    R.drawable.buttlepuerple,
    R.drawable.buttlered,
    R.drawable.finishgray,
    R.drawable.orangebottole,
    R.drawable.yellobottle,
    R.drawable.yelloishorange,
    R.drawable.oragewithleaf
)

val WeekDaysList = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
val DosageForms = listOf("Tablet", "Capsule", "Syrup", "Drops", "Injection", "Other")

// ==========================================
// STATEFUL ENTRY POINT
// ==========================================
@Composable
fun AddMedicineScreen(
    viewModel: AddMedicineViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showTimePicker by remember { mutableStateOf(false) }
    var showBottlePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        CustomTimePickerDialog(
            onDismiss = { showTimePicker = false },
            onConfirm = { time ->
                viewModel.addDoseTime(time)
                showTimePicker = false
            }
        )
    }

    if (showBottlePicker) {
        BottlePickerDialog(
            selectedId = uiState.selectedBottleId,
            onDismiss = { showBottlePicker = false },
            onSelect = { id ->
                viewModel.onBottleSelected(id)
                showBottlePicker = false
            }
        )
    }

    AddMedicineContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onNameChange = viewModel::onNameChange,
        onStrengthChange = viewModel::onStrengthChange,
        onDosageFormChange = viewModel::onDosageFormChange,
        onQuantityChange = viewModel::onTotalQuantityChange,
        onBottleClick = { showBottlePicker = true },
        onColorSelected = viewModel::onColorSelected,
        onTakeAmountChange = viewModel::onTakeAmountChange,
        onTimesPerDayChange = viewModel::onTimesPerDayChange,
        onFrequencyChange = viewModel::onFrequencyChange,
        onToggleDay = viewModel::toggleDay,
        onAddTimeClick = { showTimePicker = true },
        onRemoveTime = viewModel::removeDoseTime,
        onDurationChange = viewModel::onTreatmentDurationChange,
        onNotesChange = viewModel::onNotesChange,
        onSaveClick = { viewModel.saveMedicine(onBackClick) }
    )
}


// STATELESS UI CONTENT

@Composable
fun AddMedicineContent(
    uiState: AddMedicineUiState,
    onBackClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onStrengthChange: (String) -> Unit,
    onDosageFormChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onBottleClick: () -> Unit,
    onColorSelected: (Long) -> Unit,
    onTakeAmountChange: (Int) -> Unit,
    onTimesPerDayChange: (Int) -> Unit,
    onFrequencyChange: (String) -> Unit,
    onToggleDay: (String) -> Unit,
    onAddTimeClick: () -> Unit,
    onRemoveTime: (String) -> Unit,
    onDurationChange: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    Scaffold(
        containerColor = AmMist,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AmMist)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = onSaveClick,
                    enabled = !uiState.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmDeep,
                        contentColor = Color.White,
                        disabledContainerColor = AmDeep.copy(alpha = 0.7f),
                        disabledContentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Box(
                            Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(AmAmber),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = AmDeep, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Save medicine", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            // --- Title ---
            Text(
                "Add medicine",
                fontSize = 34.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold,
                color = AmDeep
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text("Fill in the details below", fontSize = 14.sp, color = AmSoft)

            Spacer(modifier = Modifier.height(20.dp))

            // --- Error banner ---
            uiState.errorMessage?.let { message ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFFDEDEC))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = "Error", tint = Color(0xFFC0392B))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = message,
                        color = Color(0xFFC0392B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- Medicine information ---
            SectionCard {
                SectionHeader(icon = Icons.Outlined.Medication, title = "Medicine information")

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // Clickable illustration, tinted with the chosen pill color
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color(uiState.selectedColor).copy(alpha = 0.25f))
                            .border(2.dp, Color(uiState.selectedColor), CircleShape)
                            .clickable { onBottleClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = safePainterResource(id = uiState.selectedBottleId, fallbackId = R.drawable.bluebotttle),
                            contentDescription = "Selected illustration",
                            modifier = Modifier.size(52.dp)
                        )
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Change illustration",
                            tint = AmDeep,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(AmAmber)
                                .padding(5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    OutlinedTextFieldWithIcon(
                        icon = Icons.Outlined.Medication,
                        label = "Medicine name *",
                        value = uiState.medicineName,
                        onValueChange = onNameChange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextFieldWithIcon(
                        icon = Icons.Outlined.Scale,
                        label = "Strength (e.g. 500 mg)",
                        value = uiState.strength,
                        onValueChange = onStrengthChange,
                        modifier = Modifier.weight(1.2f)
                    )
                    DosageFormDropdown(
                        selectedForm = uiState.dosageForm,
                        onFormSelected = onDosageFormChange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextFieldWithIcon(
                    icon = Icons.Outlined.Layers,
                    label = "Total quantity *",
                    value = uiState.totalQuantity,
                    onValueChange = onQuantityChange,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIconText = uiState.unit
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Pill color", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AmSoft)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TabletColorOptions.forEach { colorHex ->
                        val isSelected = colorHex == uiState.selectedColor
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(colorHex))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) AmDeep else AmTintDeep,
                                    shape = CircleShape
                                )
                                .clickable { onColorSelected(colorHex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (colorHex == 0xFFFFFFFFL) AmDeep else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Daily intake (hero-style card) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HeroShape)
                    .background(AmDeep)
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily intake", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(
                            "Dose per intake & daily frequency",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Total: ${uiState.totalDailyConsumption} ${uiState.unit.lowercase()}/day",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmDeep,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AmAmber)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Dose", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White)
                    Spacer(modifier = Modifier.width(12.dp))

                    // Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                    ) {
                        IconButton(onClick = { onTakeAmountChange(-1) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = AmDeep, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            "${uiState.takeAmount}",
                            modifier = Modifier.padding(horizontal = 8.dp),
                            fontWeight = FontWeight.Bold,
                            color = AmDeep
                        )
                        IconButton(onClick = { onTakeAmountChange(1) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = AmDeep, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    Text(uiState.dosageForm.lowercase(), fontSize = 14.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(12.dp))

                TimesPerDayDropdown(
                    selectedCount = uiState.timesPerDayCount,
                    onCountSelected = onTimesPerDayChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Medicine schedule ---
            SectionCard {
                SectionHeader(icon = Icons.Outlined.CalendarMonth, title = "Medicine schedule")

                Text("Frequency", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AmSoft)
                Spacer(modifier = Modifier.height(10.dp))

                val freqs = listOf("Every day", "Specific days", "Weekly", "Monthly", "Custom")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(freqs) { freq ->
                        val isSelected = uiState.frequency == freq
                        val chipShape = RoundedCornerShape(50)
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(if (isSelected) AmDeep else Color.White)
                                .then(if (isSelected) Modifier else Modifier.border(1.dp, AmTintDeep, chipShape))
                                .clickable { onFrequencyChange(freq) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSelected) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(AmAmber))
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                freq,
                                fontSize = 13.sp,
                                color = if (isSelected) Color.White else AmDeep,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Specific days selector
                if (uiState.frequency == "Specific days" || uiState.frequency == "Custom") {
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(AmTint)
                            .padding(12.dp)
                    ) {
                        Text("Select days", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmDeep)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WeekDaysList.forEach { day ->
                                val isDaySelected = uiState.selectedDays.contains(day)
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isDaySelected) AmDeep else Color.White)
                                        .border(1.dp, if (isDaySelected) AmDeep else AmTintDeep, CircleShape)
                                        .clickable { onToggleDay(day) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        day,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDaySelected) Color.White else AmDeep
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Dose times
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmDeep)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dose times *", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AmSoft)
                }
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(uiState.doseTimes) { time ->
                        TimeChip(text = time, onRemove = { onRemoveTime(time) })
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(50))
                                .border(1.5.dp, AmDeep, RoundedCornerShape(50))
                                .clickable { onAddTimeClick() }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = AmDeep, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add dose time", color = AmDeep, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Treatment duration ---
            SectionCard {
                SectionHeader(icon = Icons.Outlined.CalendarMonth, title = "Treatment duration")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onDurationChange(0) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = uiState.treatmentDurationOption == 0,
                        onClick = { onDurationChange(0) },
                        colors = RadioButtonDefaults.colors(selectedColor = AmDeep, unselectedColor = AmSoft)
                    )
                    Column {
                        Text("Until medicine runs out", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmDeep)
                        Text("Estimated completion date: ${uiState.calculatedEndDate}", fontSize = 12.sp, color = AmSoft)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onDurationChange(1) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = uiState.treatmentDurationOption == 1,
                        onClick = { onDurationChange(1) },
                        colors = RadioButtonDefaults.colors(selectedColor = AmDeep, unselectedColor = AmSoft)
                    )
                    Column {
                        Text("Set treatment duration", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmDeep)
                        Text("Calculated end date: ${uiState.calculatedEndDate}", fontSize = 12.sp, color = AmSoft)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Notes ---
            SectionCard {
                SectionHeader(icon = Icons.Outlined.Description, title = "Notes (optional)")

                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = onNotesChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = FieldShape,
                    colors = fieldColors(),
                    placeholder = {
                        Text("Add special instructions (e.g. take after meals)", fontSize = 13.sp, color = AmSoft)
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// SUB-COMPONENTS & DIALOGS
// ==========================================

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = AmMist,
    focusedContainerColor = Color.White,
    unfocusedBorderColor = AmTintDeep,
    focusedBorderColor = AmDeep,
    unfocusedLabelColor = AmSoft,
    focusedLabelColor = AmDeep,
    unfocusedTextColor = AmDeep,
    focusedTextColor = AmDeep,
    cursorColor = AmDeep
)

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Color.White)
            .border(1.dp, AmTintDeep, CardShape)
            .padding(18.dp),
        content = content
    )
}

@Composable
fun SectionHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 14.dp)
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(AmTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = AmDeep, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AmDeep)
    }
}

@Composable
fun OutlinedTextFieldWithIcon(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    trailingIconText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        shape = FieldShape,
        colors = fieldColors(),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, color = AmDeep),
        singleLine = true,
        label = { Text(label, fontSize = 12.sp, maxLines = 1) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = AmSoft, modifier = Modifier.size(18.dp)) },
        trailingIcon = {
            if (trailingIconText != null) {
                Text(trailingIconText, fontSize = 12.sp, color = AmDeep, modifier = Modifier.padding(end = 12.dp))
            }
        }
    )
}

@Composable
fun DosageFormDropdown(
    selectedForm: String,
    onFormSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedForm,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            shape = FieldShape,
            colors = fieldColors(),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, color = AmDeep),
            singleLine = true,
            label = { Text("Dosage form *", fontSize = 12.sp, maxLines = 1) },
            trailingIcon = {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Select form", tint = AmSoft)
            }
        )

        // Transparent layer so the whole field opens the menu
        Box(
            Modifier
                .matchParentSize()
                .clip(FieldShape)
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            DosageForms.forEach { form ->
                DropdownMenuItem(
                    text = { Text(form, fontSize = 14.sp, color = AmDeep) },
                    onClick = {
                        onFormSelected(form)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Styled for the dark "Daily intake" card. */
@Composable
fun TimesPerDayDropdown(
    selectedCount: Int,
    onCountSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(1, 2, 3, 4, 5, 6)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.14f))
                .clickable { expanded = true }
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$selectedCount time(s) / day",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White)
        ) {
            options.forEach { count ->
                DropdownMenuItem(
                    text = { Text("$count time(s) a day", fontSize = 14.sp, color = AmDeep) },
                    onClick = {
                        onCountSelected(count)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun TimeChip(text: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(AmTint)
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = AmDeep, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 13.sp, color = AmDeep, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Remove",
            tint = AmDeep,
            modifier = Modifier
                .size(14.dp)
                .clickable { onRemove() }
        )
    }
}

@Composable
fun BottlePickerDialog(
    selectedId: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Select illustration",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AmDeep
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items(MedicineIllustrations) { bottleId ->
                    val isSelected = bottleId == selectedId
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) AmTint else AmMist)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) AmDeep else AmTintDeep,
                                shape = CircleShape
                            )
                            .clickable { onSelect(bottleId) },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = safePainterResource(id = bottleId, fallbackId = R.drawable.bluebotttle),
                            contentDescription = "Illustration option",
                            modifier = Modifier.size(46.dp)
                        )
                        if (isSelected) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Selected",
                                tint = AmDeep,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(18.dp)
                                    .background(Color.White, CircleShape)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = AmDeep, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val timePickerState = rememberTimePickerState(is24Hour = false)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AmTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Alarm, contentDescription = null, tint = AmDeep, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Select dose time", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AmDeep)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomEnd = 28.dp, bottomStart = 10.dp))
                        .background(AmDeep)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hour = if (timePickerState.hour == 0) 12 else if (timePickerState.hour > 12) timePickerState.hour - 12 else timePickerState.hour
                    val minute = if (timePickerState.minute < 10) "0${timePickerState.minute}" else "${timePickerState.minute}"
                    val amPm = if (timePickerState.hour >= 12) "PM" else "AM"

                    Text("$hour : $minute", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(amPm, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AmAmber)
                }

                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = AmTint,
                        selectorColor = AmDeep,
                        clockDialSelectedContentColor = Color.White,
                        clockDialUnselectedContentColor = AmDeep,
                        periodSelectorBorderColor = AmTintDeep,
                        periodSelectorSelectedContainerColor = AmTint,
                        periodSelectorSelectedContentColor = AmDeep,
                        periodSelectorUnselectedContentColor = AmSoft,
                        timeSelectorSelectedContainerColor = AmTint,
                        timeSelectorSelectedContentColor = AmDeep,
                        timeSelectorUnselectedContainerColor = AmMist,
                        timeSelectorUnselectedContentColor = AmDeep
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hour = timePickerState.hour
                    val minute = timePickerState.minute
                    val amPm = if (hour >= 12) "PM" else "AM"
                    val hour12 = when {
                        hour == 0 -> 12
                        hour > 12 -> hour - 12
                        else -> hour
                    }
                    val minuteStr = if (minute < 10) "0$minute" else "$minute"
                    onConfirm("$hour12:$minuteStr $amPm")
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmDeep, contentColor = Color.White),
                shape = RoundedCornerShape(50)
            ) {
                Text("Add time", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AmDeep, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

// ==========================================
// PREVIEW
// ==========================================
@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun PreviewAddMedicine() {
    MaterialTheme {
        AddMedicineContent(
            uiState = AddMedicineUiState(),
            onBackClick = {},
            onNameChange = {},
            onStrengthChange = {},
            onDosageFormChange = {},
            onQuantityChange = {},
            onBottleClick = {},
            onColorSelected = {},
            onTakeAmountChange = {},
            onTimesPerDayChange = {},
            onFrequencyChange = {},
            onToggleDay = {},
            onAddTimeClick = {},
            onRemoveTime = {},
            onDurationChange = {},
            onNotesChange = {},
            onSaveClick = {}
        )
    }
}