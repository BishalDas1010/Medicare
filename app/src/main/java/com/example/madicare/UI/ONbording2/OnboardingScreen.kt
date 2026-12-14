package com.example.madicare.UI.ONbording2

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

// --- Colors ---
val PrimaryGreen = Color(0xFF0E5A38)
val TextDark = Color(0xFF1E1E1E)
val TextGrey = Color(0xFF757575)
val BorderGrey = Color(0xFFE0E0E0)
val LightGreenBg = Color(0xFFE8F5E9)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingFlow(
    viewModel: OnboardingViewModel = hiltViewModel(),
    onSetupComplete: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.isSetupComplete) {
        if (uiState.isSetupComplete) {
            onSetupComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
    ) {
        TopProgressBar(
            currentPage = pagerState.currentPage,
            totalPages = 3,
            onBackClick = {
                if (pagerState.currentPage > 0) {
                    coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }
            }
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> ProfileScreen(
                    uiState = uiState.profile,
                    onNameChange = viewModel::onFullNameChange,
                    onEmailChange = viewModel::onEmailChange,
                    onDobChange = viewModel::onDobChange,
                    onNextClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(1) }
                    }
                )
                1 -> HealthInfoScreen(
                    uiState = uiState.health,
                    onBloodGroupChange = viewModel::onBloodGroupChange,
                    onAllergiesChange = viewModel::onAllergiesChange,
                    onHealthConditionsChange = viewModel::onHealthConditionsChange,
                    onEmergencyContactChange = viewModel::onEmergencyContactChange,
                    onSkipClick = { coroutineScope.launch { pagerState.animateScrollToPage(2) } },
                    onNextClick = { coroutineScope.launch { pagerState.animateScrollToPage(2) } }
                )
                2 -> PreferencesScreen(
                    uiState = uiState.preferences,
                    onNotificationsToggle = viewModel::onNotificationsToggle,
                    onVibrationToggle = viewModel::onVibrationToggle,
                    onAlarmSoundChange = viewModel::onAlarmSoundChange,
                    onLanguageChange = viewModel::onLanguageChange,
                    onCompleteClick = viewModel::completeSetup
                )
            }
        }
    }
}

@Composable
fun TopProgressBar(currentPage: Int, totalPages: Int, onBackClick: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${currentPage + 1} of $totalPages",
                color = TextGrey,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { (currentPage + 1).toFloat() / totalPages },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = PrimaryGreen,
            trackColor = BorderGrey
        )
    }
}

@Composable
fun ProfileScreen(
    uiState: ProfileData,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onDobChange: (String) -> Unit,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.size(40.dp))
        Text(text = "Create Your Profile", fontSize = 30.sp, fontWeight = FontWeight.W800, color = TextDark)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Let's start with some basic\ninformation", fontWeight = FontWeight.W600, fontSize = 14.sp, color = TextGrey, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(32.dp))

        // Avatar
        Box(modifier = Modifier.size(120.dp)) {
            Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFFE8EEF2)), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.Person, contentDescription = null, modifier = Modifier.fillMaxSize().padding(5.dp), tint = Color(0xFF9EACB8))
            }
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(PrimaryGreen).align(Alignment.BottomEnd).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        CustomTextField(
            icon = Icons.Outlined.Person,
            placeholder = "Full Name",
            value = uiState.fullName,
            onValueChange = onNameChange
        )
        Spacer(modifier = Modifier.height(18.dp))
        CustomTextField(
            icon = Icons.Outlined.Email,
            placeholder = "Email Address",
            value = uiState.email,
            onValueChange = onEmailChange
        )
        Spacer(modifier = Modifier.height(18.dp))
        CustomTextField(
            icon = Icons.Outlined.DateRange,
            placeholder = "Date of Birth (Optional)",
            value = uiState.dob,
            onValueChange = onDobChange
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onNextClick,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(bottom = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = "Next", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
fun HealthInfoScreen(
    uiState: HealthData,
    onBloodGroupChange: (String) -> Unit,
    onAllergiesChange: (String) -> Unit,
    onHealthConditionsChange: (String) -> Unit,
    onEmergencyContactChange: (String) -> Unit,
    onSkipClick: () -> Unit,
    onNextClick: () -> Unit
) {
    var showBloodGroupMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Health Information",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Help us provide better care and reminders (Optional)",
            fontSize = 13.sp,
            color = TextGrey,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Blood Group Dropdown
        Text(text = "Blood Group", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = uiState.bloodGroup.ifBlank { "Select Blood Group" },
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showBloodGroupMenu = true },
                enabled = false,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = if (uiState.bloodGroup.isNotBlank()) TextDark else TextGrey,
                    disabledBorderColor = BorderGrey,
                    disabledContainerColor = Color.White
                ),
                trailingIcon = {
                    IconButton(onClick = { showBloodGroupMenu = true }) {
                        Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextGrey)
                    }
                }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showBloodGroupMenu = true }
            )
            DropdownMenu(
                expanded = showBloodGroupMenu,
                onDismissRequest = { showBloodGroupMenu = false }
            ) {
                listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-").forEach { bg ->
                    DropdownMenuItem(
                        text = { Text(bg) },
                        onClick = {
                            onBloodGroupChange(bg)
                            showBloodGroupMenu = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Allergies
        Text(text = "Allergies", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(modifier = Modifier.height(4.dp))
        CustomTextField(
            icon = Icons.Outlined.Favorite,
            placeholder = "e.g. Penicillin, Nuts",
            value = uiState.allergies,
            onValueChange = onAllergiesChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Health Conditions
        Text(text = "Health Conditions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(modifier = Modifier.height(4.dp))
        CustomTextField(
            icon = Icons.Outlined.MedicalServices,
            placeholder = "e.g. Diabetes, Hypertension",
            value = uiState.healthConditions,
            onValueChange = onHealthConditionsChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Emergency Contact
        Text(text = "Emergency Contact", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(modifier = Modifier.height(4.dp))
        CustomTextField(
            icon = Icons.Outlined.Phone,
            placeholder = "Emergency Phone Number",
            value = uiState.emergencyContact,
            onValueChange = onEmergencyContactChange
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onSkipClick) {
                Text(text = "Skip", color = TextDark, fontWeight = FontWeight.Medium)
            }
            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .width(160.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Next", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
}

@Composable
fun PreferencesScreen(
    uiState: PreferencesData,
    onNotificationsToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onAlarmSoundChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onCompleteClick: () -> Unit
) {
    var showSoundMenu by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(text = "Your Preferences", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Customize your MediCare\nexperience", fontSize = 14.sp, color = TextGrey, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(32.dp))

        PreferenceRowSwitch(
            icon = Icons.Filled.Notifications,
            title = "Enable Notifications",
            checked = uiState.notificationsEnabled,
            onCheckedChange = onNotificationsToggle
        )
        Spacer(modifier = Modifier.height(16.dp))

        Box {
            PreferenceRowDropdown(
                icon = Icons.Filled.MusicNote,
                title = "Alarm Sound",
                value = uiState.alarmSound,
                onClick = { showSoundMenu = true }
            )
            DropdownMenu(
                expanded = showSoundMenu,
                onDismissRequest = { showSoundMenu = false }
            ) {
                listOf("Gentle Bell", "Classic", "Chime").forEach { sound ->
                    DropdownMenuItem(
                        text = { Text(sound) },
                        onClick = {
                            onAlarmSoundChange(sound)
                            showSoundMenu = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        PreferenceRowSwitch(
            icon = Icons.Filled.Vibration,
            title = "Vibration",
            checked = uiState.vibrationEnabled,
            onCheckedChange = onVibrationToggle
        )
        Spacer(modifier = Modifier.height(16.dp))

        Box {
            PreferenceRowDropdown(
                icon = Icons.Filled.Language,
                title = "Language",
                value = uiState.language,
                onClick = { showLanguageMenu = true }
            )
            DropdownMenu(
                expanded = showLanguageMenu,
                onDismissRequest = { showLanguageMenu = false }
            ) {
                listOf("English", "Spanish", "French").forEach { lang ->
                    DropdownMenuItem(
                        text = { Text(lang) },
                        onClick = {
                            onLanguageChange(lang)
                            showLanguageMenu = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onCompleteClick,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = "Complete Setup", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(imageVector = Icons.Filled.Check, contentDescription = null)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(LightGreenBg).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(PrimaryGreen), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "You're all set!", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                Text(text = "Welcome to MediCare", fontSize = 12.sp, color = TextGrey)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- Reusable Components ---

@Composable
fun CustomTextField(
    icon: ImageVector,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = TextGrey, fontWeight = FontWeight.W500, fontSize = 16.sp) },
        leadingIcon = { Icon(imageVector = icon, modifier = Modifier.size(24.dp), contentDescription = null, tint = TextGrey) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = BorderGrey,
            focusedBorderColor = PrimaryGreen
        ),
        singleLine = true
    )
}

@Composable
fun PreferenceRowSwitch(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = TextDark)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = TextDark, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = BorderGrey,
                uncheckedBorderColor = BorderGrey
            )
        )
    }
}

@Composable
fun PreferenceRowDropdown(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = TextDark)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = TextDark, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(text = value, color = TextGrey, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = TextGrey,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Preview(name = "Full Flow (Main)", showBackground = true, device = "id:pixel_5")
@Composable
fun PreviewOnboardingFlow() {
    MaterialTheme {
        OnboardingFlow()
    }
}
