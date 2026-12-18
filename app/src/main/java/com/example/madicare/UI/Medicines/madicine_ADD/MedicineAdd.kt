package com.example.madicare.UI.Medicines.madicine_ADD

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.madicare.R
import com.example.madicare.util.safePainterResource

// ==========================================
// COLORS (teal palette from onboarding, Light & Dark)
// ==========================================
import com.example.madicare.ui.theme.LightAddColors
import com.example.madicare.ui.theme.DarkAddColors
import com.example.madicare.ui.theme.AddColors

@Composable
private fun addColors(): AddColors = if (isSystemInDarkTheme()) DarkAddColors else LightAddColors

private val CardShape = RoundedCornerShape(24.dp)
private val FieldShape = RoundedCornerShape(16.dp)
private val HeroShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomEnd = 32.dp, bottomStart = 12.dp)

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

// ==========================================
// STATELESS UI CONTENT
// ==========================================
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
    val c = addColors()

    @OptIn(ExperimentalMaterial3Api::class)
    Scaffold(
        containerColor = c.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Add medicine",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary
                        )
                        Text(
                            "Fill in the details below",
                            fontSize = 12.sp,
                            color = c.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = c.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = c.background,
                    titleContentColor = c.textPrimary
                ),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = onSaveClick,
                    enabled = !uiState.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.primary,
                        contentColor = Color.White,
                        disabledContainerColor = c.primary.copy(alpha = 0.6f),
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
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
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
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {

            // --- Error banner ---
            uiState.errorMessage?.let { message ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.errorBg)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = "Error", tint = c.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = message,
                        color = c.error,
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
                            tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(c.primary)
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

                Text("Pill color", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.textSecondary)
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
                                    color = if (isSelected) c.primaryText else c.line,
                                    shape = CircleShape
                                )
                                .clickable { onColorSelected(colorHex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (colorHex == 0xFFFFFFFFL) c.primaryText else Color.White,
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
                    .background(c.heroBg)
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily intake", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
                        Text(
                            "Dose per intake & daily frequency",
                            fontSize = 12.sp,
                            color = c.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Total: ${uiState.totalDailyConsumption} ${uiState.unit.lowercase()}/day",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14363F),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(c.yellow)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Dose", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.textPrimary)
                    Spacer(modifier = Modifier.width(12.dp))

                    // Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(c.surface)
                    ) {
                        IconButton(onClick = { onTakeAmountChange(-1) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = c.primary, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            "${uiState.takeAmount}",
                            modifier = Modifier.padding(horizontal = 8.dp),
                            fontWeight = FontWeight.Bold,
                            color = c.textPrimary
                        )
                        IconButton(onClick = { onTakeAmountChange(1) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = c.primary, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    Text(uiState.dosageForm.lowercase(), fontSize = 14.sp, color = c.textPrimary)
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
                SectionHeader(icon = Icons.Outlined.CalendarMonth, title = "Medicine schedule", iconBg = c.yellowBg, iconTint = c.yellow)

                Text("Frequency", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.textSecondary)
                Spacer(modifier = Modifier.height(10.dp))

                val freqs = listOf("Every day", "Specific days", "Weekly", "Monthly", "Custom")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(freqs) { freq ->
                        val isSelected = uiState.frequency == freq
                        val chipShape = RoundedCornerShape(50)
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(if (isSelected) c.primary else c.surface)
                                .then(if (isSelected) Modifier else Modifier.border(1.dp, c.line, chipShape))
                                .clickable { onFrequencyChange(freq) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                freq,
                                fontSize = 13.sp,
                                color = if (isSelected) Color.White else c.textPrimary,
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
                            .clip(RoundedCornerShape(16.dp))
                            .background(c.yellowBg)
                            .padding(12.dp)
                    ) {
                        Text("Select days", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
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
                                        .background(if (isDaySelected) c.primary else c.surface)
                                        .border(1.dp, if (isDaySelected) c.primary else c.line, CircleShape)
                                        .clickable { onToggleDay(day) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        day,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDaySelected) Color.White else c.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Dose times
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(18.dp), tint = c.primaryText)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dose times *", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.textSecondary)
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
                                .border(1.5.dp, c.primaryText, RoundedCornerShape(50))
                                .clickable { onAddTimeClick() }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = c.primaryText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add dose time", color = c.primaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Treatment duration ---
            SectionCard {
                SectionHeader(icon = Icons.Outlined.CalendarMonth, title = "Treatment duration", iconBg = c.peachBg, iconTint = c.peach)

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
                        colors = RadioButtonDefaults.colors(selectedColor = c.primaryText, unselectedColor = c.textSecondary)
                    )
                    Column {
                        Text("Until medicine runs out", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.textPrimary)
                        Text("Estimated completion date: ${uiState.calculatedEndDate}", fontSize = 12.sp, color = c.textSecondary)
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
                        colors = RadioButtonDefaults.colors(selectedColor = c.primaryText, unselectedColor = c.textSecondary)
                    )
                    Column {
                        Text("Set treatment duration", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.textPrimary)
                        Text("Calculated end date: ${uiState.calculatedEndDate}", fontSize = 12.sp, color = c.textSecondary)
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
                        Text("Add special instructions (e.g. take after meals)", fontSize = 13.sp, color = c.textSecondary)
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
private fun fieldColors(): TextFieldColors {
    val c = addColors()
    return OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = c.fieldBg,
        focusedContainerColor = c.surface,
        unfocusedBorderColor = c.line,
        focusedBorderColor = c.primaryText,
        unfocusedLabelColor = c.textSecondary,
        focusedLabelColor = c.primaryText,
        unfocusedTextColor = c.textPrimary,
        focusedTextColor = c.textPrimary,
        cursorColor = c.primaryText
    )
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    val c = addColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(c.surface)
            .border(1.dp, c.line, CardShape)
            .padding(18.dp),
        content = content
    )
}

@Composable
fun SectionHeader(
    icon: ImageVector,
    title: String,
    iconBg: Color? = null,
    iconTint: Color? = null
) {
    val c = addColors()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 14.dp)
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconBg ?: c.tintBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint ?: c.tintIcon, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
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
    val c = addColors()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        shape = FieldShape,
        colors = fieldColors(),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, color = c.textPrimary),
        singleLine = true,
        label = { Text(label, fontSize = 12.sp, maxLines = 1) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(18.dp)) },
        trailingIcon = {
            if (trailingIconText != null) {
                Text(trailingIconText, fontSize = 12.sp, color = c.textPrimary, modifier = Modifier.padding(end = 12.dp))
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
    val c = addColors()
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedForm,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            shape = FieldShape,
            colors = fieldColors(),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, color = c.textPrimary),
            singleLine = true,
            label = { Text("Dosage form *", fontSize = 12.sp, maxLines = 1) },
            trailingIcon = {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Select form", tint = c.textSecondary)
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
            modifier = Modifier.background(c.surface)
        ) {
            DosageForms.forEach { form ->
                DropdownMenuItem(
                    text = { Text(form, fontSize = 14.sp, color = c.textPrimary) },
                    onClick = {
                        onFormSelected(form)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Styled for the teal "Daily intake" card. */
@Composable
fun TimesPerDayDropdown(
    selectedCount: Int,
    onCountSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = addColors()
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(1, 2, 3, 4, 5, 6)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(c.surface)
                .clickable { expanded = true }
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "$selectedCount time(s) / day",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = c.textPrimary
            )
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(c.surface)
        ) {
            options.forEach { count ->
                DropdownMenuItem(
                    text = { Text("$count time(s) a day", fontSize = 14.sp, color = c.textPrimary) },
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
    val c = addColors()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(c.tintBg)
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = c.primaryText, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 13.sp, color = c.textPrimary, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Remove",
            tint = c.textSecondary,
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
    val c = addColors()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Select illustration",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = c.textPrimary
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
                            .background(if (isSelected) c.tintBg else c.fieldBg)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) c.primaryText else c.line,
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
                                tint = c.primaryText,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(18.dp)
                                    .background(c.surface, CircleShape)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = c.primaryText, fontWeight = FontWeight.Bold)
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
    val c = addColors()
    val timePickerState = rememberTimePickerState(is24Hour = false)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(c.tintBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Alarm, contentDescription = null, tint = c.primaryText, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Select dose time", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.textPrimary)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 10.dp))
                        .background(c.primary)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hour = if (timePickerState.hour == 0) 12 else if (timePickerState.hour > 12) timePickerState.hour - 12 else timePickerState.hour
                    val minute = if (timePickerState.minute < 10) "0${timePickerState.minute}" else "${timePickerState.minute}"
                    val amPm = if (timePickerState.hour >= 12) "PM" else "AM"

                    Text("$hour : $minute", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(amPm, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
                }

                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = c.tintBg,
                        selectorColor = c.primary,
                        clockDialSelectedContentColor = Color.White,
                        clockDialUnselectedContentColor = c.textPrimary,
                        periodSelectorBorderColor = c.line,
                        periodSelectorSelectedContainerColor = c.tintBg,
                        periodSelectorSelectedContentColor = c.primaryText,
                        periodSelectorUnselectedContainerColor = c.surface,
                        periodSelectorUnselectedContentColor = c.textSecondary,
                        timeSelectorSelectedContainerColor = c.tintBg,
                        timeSelectorSelectedContentColor = c.primaryText,
                        timeSelectorUnselectedContainerColor = c.fieldBg,
                        timeSelectorUnselectedContentColor = c.textPrimary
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
                colors = ButtonDefaults.buttonColors(containerColor = c.primary, contentColor = Color.White),
                shape = RoundedCornerShape(50)
            ) {
                Text("Add time", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = c.textSecondary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

// ==========================================
// PREVIEWS
// ==========================================
@Preview(showBackground = true, device = "id:pixel_5", name = "Add Medicine - Light")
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

@Preview(
    showBackground = true,
    device = "id:pixel_5",
    name = "Add Medicine - Dark",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PreviewAddMedicineDark() {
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