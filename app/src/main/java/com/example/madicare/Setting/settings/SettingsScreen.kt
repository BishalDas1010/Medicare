package com.example.madicare.Setting.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.example.madicare.util.ProfileImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.madicare.Setting.settings.Onapplock.PinKeypadOverlay
import com.example.madicare.Setting.settings.backupAndSync.BackupSyncRoute
import com.example.madicare.Setting.settings.systempermision.SystemRemindersPermissionScreen
import com.example.madicare.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    reminderSound: String = "Nature",
    theme: String = "System",
    backupSync: String = "On",
    appLock: String = "Off",
    language: String = "English",
    appData: String = "Appdata",
    onBackClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onReminderSoundClick: () -> Unit = {},
    onThemeClick: () -> Unit = {},
    onBackupSyncClick: () -> Unit = {},
    onAppLockClick: () -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onClearDataClick: () -> Unit = {},
    onNavigateToTestCenter: () -> Unit = {},
    onNavigateToOnboarding: () -> Unit = {}
) {
    val settingsState by viewModel.uiState.collectAsState()
    SettingsScreenContent(
        settingsState = settingsState,
        userName = settingsState.userName,
        reminderSound = reminderSound,
        theme = theme,
        backupSync = backupSync,
        appLock = appLock,
        language = language,
        appData = appData,
        onBackClick = onBackClick,
        onAccountClick = onAccountClick,
        onNotificationsClick = onNotificationsClick,
        onReminderSoundClick = onReminderSoundClick,
        onThemeClick = onThemeClick,
        onBackupSyncClick = onBackupSyncClick,
        onAppLockClick = onAppLockClick,
        onLanguageClick = onLanguageClick,
        onAboutClick = onAboutClick,
        onClearDataClick = onClearDataClick,
        onNavigateToTestCenter = onNavigateToTestCenter,
        onNavigateToOnboarding = onNavigateToOnboarding,
        onClearDataClicked = { viewModel.onClearDataClicked() },
        onCancelClearData = { viewModel.cancelClearData() },
        onConfirmClearAllData = { viewModel.confirmClearAllData() },
        onPinDigitEntered = { viewModel.onPinDigitEntered(it) },
        onPinDelete = { viewModel.onPinDelete() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    settingsState: SettingsUiState = SettingsUiState(),
    userName: String = settingsState.userName,
    reminderSound: String = "Nature",
    theme: String = "System",
    backupSync: String = "On",
    appLock: String = "Off",
    language: String = "English",
    appData: String = "Appdata",
    onBackClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onReminderSoundClick: () -> Unit = {},
    onThemeClick: () -> Unit = {},
    onBackupSyncClick: () -> Unit = {},
    onAppLockClick: () -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    onClearDataClick: () -> Unit = {},
    onNavigateToTestCenter: () -> Unit = {},
    onNavigateToOnboarding: () -> Unit = {},
    onClearDataClicked: () -> Unit = {},
    onCancelClearData: () -> Unit = {},
    onConfirmClearAllData: () -> Unit = {},
    onPinDigitEntered: (Char) -> Unit = {},
    onPinDelete: () -> Unit = {}
) {
    var selectedSetting by remember { mutableStateOf<String?>(null) }
//this manage the screen
    if (selectedSetting == "System Reminders & Permissions") {
        SystemRemindersPermissionScreen(
            onBack = { selectedSetting = null }
        )
        return
    } else if (selectedSetting == "Backup & Sync" ){
        BackupSyncRoute(
            onBackClick = { selectedSetting = null }
        )
        return
    }else if (selectedSetting != null) {

        PlaceholderDetailScreen(
            title = selectedSetting!!,
            onBack = { selectedSetting = null }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Settings",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextMain
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ScreenBg,
                        titleContentColor = TextMain
                    ),
                    windowInsets = WindowInsets(0, 0, 0, 0)
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = ScreenBg
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Account card
                AccountCard(
                    name = userName,
                    photoUrl = settingsState.profilePhotoUrl,
                    photoRes = settingsState.profilePhotoRes,
                    onClick = onAccountClick
                )

                // App Preferences
                SectionHeader("App Preferences")

//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(horizontal = 16.dp, vertical = 12.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        imageVector = Icons.Outlined.Notifications,
//                        contentDescription = "Notifications",
//                        tint = TextMain,
//                        modifier = Modifier.size(30.dp)
//                    )
//
//                    Spacer(modifier = Modifier.width(16.dp))
//
//                    Text(
//                        text = "Notification",
//                        modifier = Modifier.weight(1f)
//                    )
//                    var isToggled by rememberSaveable { mutableStateOf(false) }
//
//                    Switch(
//                        checked = isToggled,
//                        onCheckedChange = { isToggled = it }
//                    )
   //             }

                SettingRow(
                    Icons.Outlined.Notifications,
                    "System Reminders & Permissions",
                    "Required & Status",
                    onClick = {
                        selectedSetting = "System Reminders & Permissions"
                    }
                )
                SettingRow(
                    Icons.Default.VolumeUp,
                    "Reminder Sound",
                    reminderSound,
                    onClick = {
                        onReminderSoundClick()
                        selectedSetting = "Reminder Sound"
                    }
                )
                SettingRow(
                    Icons.Default.Palette,
                    "Theme",
                    theme,
                    onClick = {
                        onThemeClick()
                        selectedSetting = "Theme"
                    }
                )

                // Data & Sync
                SectionHeader("Data & Sync")
                SettingRow(
                    Icons.Default.Sync,
                    "Backup & Sync",
                    backupSync,
                    onClick = {
                        onBackupSyncClick()
                        selectedSetting = "Backup & Sync"
                    }
                )

                // Security
                SectionHeader("Security")
                SettingRow(
                    Icons.Default.Lock,
                    "App Lock",
                    appLock,
                    onClick = {
                        onAppLockClick()
                        selectedSetting = "App Lock"
                    }
                )
                SettingRow(
                    Icons.Default.Language,
                    "Language",
                    language,
                    onClick = {
                        onLanguageClick()
                        selectedSetting = "Language"
                    }
                )
                SettingRow(
                    Icons.Default.Delete,
                    "Clear all data",
                    appData,
                    onClick = {
                        onClearDataClicked()
                    }
                )

                // About
                SectionHeader("About")
                SettingRow(
                    Icons.Default.Info,
                    "About MediCare",
                    onClick = {
                        onAboutClick()
                        selectedSetting = "About MediCare"
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Dialogs & PIN Overlay for Clear All Data
        if (settingsState.showClearDataConfirmation) {
            AlertDialog(
                onDismissRequest = onCancelClearData,
                title = { Text("Clear All Data") },
                text = { Text("Are you sure you want to delete all medicines, profile, and app data? This action cannot be undone.") },
                confirmButton = {
                    TextButton(onClick = onConfirmClearAllData) {
                        Text("Delete Everything", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onCancelClearData) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (settingsState.showPinVerificationForClear) {
            PinKeypadOverlay(
                title = "Enter PIN",
                subtitle = settingsState.errorMessage ?: "Enter your 4-digit PIN to authorize clearing data",
                enteredPinLength = settingsState.enteredPin.length,
                showBiometric = false,
                onDigitClick = onPinDigitEntered,
                onDeleteClick = onPinDelete,
                onCancel = onCancelClearData,
                onBiometricClick = {}
            )
        }

        if (settingsState.isCleared) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Data Cleared") },
                text = { Text("All app data has been successfully deleted.") },
                confirmButton = {
                    TextButton(onClick = {
                        onNavigateToOnboarding()
                    }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceholderDetailScreen(
    title: String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextMain
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScreenBg,
                    titleContentColor = TextMain
                ),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = ScreenBg
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "This screen is coming soon",
                    fontSize = 14.sp,
                    color = TextSub
                )
            }
        }
    }
}

@Composable
private fun AccountCard(
    name: String,
    photoUrl: String? = null,
    photoRes: Int = com.example.madicare.R.drawable.user,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(LightGreenBg),
                contentAlignment = Alignment.Center
            ) {
                ProfileImage(
                    photoUrl = photoUrl,
                    photoRes = photoRes,
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextMain
                )
                Text(name, fontSize = 12.sp, color = TextSub)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMain,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = TextMain,
        modifier = Modifier.padding(start = 2.dp, top = 8.dp)
    )
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = PrimaryGreen,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextMain,
                modifier = Modifier.weight(1f)
            )

            if (value != null) {
                Text(value, fontSize = 13.sp, color = TextSub)
                Spacer(modifier = Modifier.width(2.dp))
            }

            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMain,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun SystemRemindersPermissionScreen(
//    onBack: () -> Unit
//) {
//    val context = LocalContext.current
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = {
//                    Text(
//                        "System Reminders & Permissions",
//                        fontWeight = FontWeight.SemiBold,
//                        fontSize = 18.sp
//                    )
//                },
//                navigationIcon = {
//                    IconButton(onClick = onBack) {
//                        Icon(
//                            Icons.AutoMirrored.Filled.ArrowBack,
//                            contentDescription = "Back",
//                            tint = TextMain
//                        )
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = ScreenBg,
//                    titleContentColor = TextMain
//                ),
//                windowInsets = WindowInsets(0, 0, 0, 0)
//            )
//        },
//        contentWindowInsets = WindowInsets(0, 0, 0, 0),
//        containerColor = ScreenBg
//    ) { paddingValues ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(paddingValues)
//                .verticalScroll(rememberScrollState())
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            Card(
//                colors = CardDefaults.cardColors(containerColor = LightGreenBg),
//                shape = RoundedCornerShape(16.dp),
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Column(modifier = Modifier.padding(16.dp)) {
//                    Text(
//                        text = "Why Permissions Are Required",
//                        fontWeight = FontWeight.Bold,
//                        fontSize = 16.sp,
//                        color = PrimaryGreen
//                    )
//                    Spacer(modifier = Modifier.height(6.dp))
//                    Text(
//                        text = "MediCare relies on system alarms and notifications to ensure you never miss your medication schedule. Below are the required permissions for system reminders to function reliably:",
//                        fontSize = 13.sp,
//                        color = TextMain
//                    )
//                }
//            }
//
//            PermissionItemCard(
//                title = "Exact Alarm Permission",
//                subtitle = "SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM",
//                description = "Required to trigger medication reminders precisely at your scheduled times without delay.",
//                isGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
//                    alarmManager?.canScheduleExactAlarms() == true
//                } else {
//                    true
//                }
//            )
//
//            PermissionItemCard(
//                title = "Notification Permission",
//                subtitle = "POST_NOTIFICATIONS",
//                description = "Required on Android 13 (API 33) and above to display medicine reminder alerts in your notification bar.",
//                isGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    ContextCompat.checkSelfPermission(
//                        context,
//                        android.Manifest.permission.POST_NOTIFICATIONS
//                    ) == PackageManager.PERMISSION_GRANTED
//                } else {
//                    true
//                }
//            )
//
//            PermissionItemCard(
//                title = "Full-Screen Intent Reminder",
//                subtitle = "USE_FULL_SCREEN_INTENT",
//                description = "Allows incoming medicine alarms to show full-screen alerts and sound alarms even when your phone is locked or screen is off.",
//                isGranted = true
//            )
//
//            PermissionItemCard(
//                title = "Boot Completed Receiver",
//                subtitle = "RECEIVE_BOOT_COMPLETED",
//                description = "Automatically restores all active medication alarms and schedules after your device restarts.",
//                isGranted = true
//            )
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            Card(
//                colors = CardDefaults.cardColors(containerColor = CardBg),
//                shape = RoundedCornerShape(12.dp),
//                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable {
//                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
//                            data = Uri.fromParts("package", context.packageName, null)
//                        }
//                        context.startActivity(intent)
//                    }
//            ) {
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(16.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        Icons.Default.Info,
//                        contentDescription = null,
//                        tint = PrimaryGreen,
//                        modifier = Modifier.size(24.dp)
//                    )
//                    Spacer(modifier = Modifier.width(12.dp))
//                    Column(modifier = Modifier.weight(1f)) {
//                        Text(
//                            text = "Open System App Settings",
//                            fontWeight = FontWeight.Bold,
//                            fontSize = 14.sp,
//                            color = TextMain
//                        )
//                        Text(
//                            text = "Tap here to manage permissions and alarms in system settings",
//                            fontSize = 12.sp,
//                            color = TextSub
//                        )
//                    }
//                    Icon(
//                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
//                        contentDescription = null,
//                        tint = TextMain,
//                        modifier = Modifier.size(20.dp)
//                    )
//                }
//            }
//        }
//    }
//}

@Composable
fun PermissionItemCard(
    title: String,
    subtitle: String,
    description: String,
    isGranted: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextMain
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSub
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isGranted) LightGreenBg else Color(0xFFFFEBEE))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isGranted) "Granted" else "Action Required",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGranted) PrimaryGreen else Color(0xFFD32F2F)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                fontSize = 13.sp,
                color = TextSub
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    MaterialTheme {
        // Use SettingsScreenContent in preview to avoid HiltViewModel factory creation errors (BridgeContext)
        SettingsScreenContent()
    }
}
