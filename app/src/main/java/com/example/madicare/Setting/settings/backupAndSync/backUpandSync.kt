package com.example.madicare.Setting.settings.backupAndSync

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.madicare.R

// ==========================================
// COLORS
// ==========================================
private val BgMint = Color(0xFFF3F8F4)
private val PrimaryGreen = Color(0xFF176B40)
private val LightMint = Color(0xFFE4F2E8)
private val TextDark = Color(0xFF1E2922)
private val TextGray = Color(0xFF6E7B73)
private val OutlineGreen = Color(0xFF176B40)

// ==========================================
// STATEFUL ROUTE (Connects ViewModel to UI)
// ==========================================
@Composable
fun BackupSyncRoute(
    viewModel: BackupSyncViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Listen for user messages (Toast/Snackbar)
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    BackupSyncContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onSettingsClick = onSettingsClick,
        onAutoBackupToggle = viewModel::toggleAutoBackup,
        onGoogleConnectToggle = viewModel::toggleGoogleConnection,
        onBackupNowClick = viewModel::backupNow,
        onRestoreClick = viewModel::restoreData
    )
}

// ==========================================
// STATELESS CONTENT (Pure UI)
// ==========================================
@Composable
fun BackupSyncContent(
    uiState: BackupSyncUiState,
    onBackClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onAutoBackupToggle: (Boolean) -> Unit = {},
    onGoogleConnectToggle: () -> Unit = {},
    onBackupNowClick: () -> Unit = {},
    onRestoreClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMint)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 40.dp)
    ) {
        TopBar()

        Spacer(modifier = Modifier.height(24.dp))

        HeroBanner()

        Spacer(modifier = Modifier.height(20.dp))

        AutomaticBackupCard(
            isEnabled = uiState.isAutoBackupEnabled,
            onToggle = onAutoBackupToggle
        )

        Spacer(modifier = Modifier.height(12.dp))

        CloudStorageCard(
            isConnected = uiState.isGoogleAccountConnected,
            onConnectClick = onGoogleConnectToggle
        )

        Spacer(modifier = Modifier.height(12.dp))

        LastBackupCard(lastBackupTime = uiState.lastBackupTime)

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        ActionButton(
            icon = Icons.Outlined.CloudUpload,
            title = if (uiState.isBackingUp) "Backing up..." else "Backup Now",
            subtitle = "Upload your latest data to cloud",
            isPrimary = true,
            isLoading = uiState.isBackingUp,
            onClick = onBackupNowClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        ActionButton(
            icon = Icons.Outlined.Download,
            title = if (uiState.isRestoring) "Restoring..." else "Restore Data",
            subtitle = "Get your data from cloud",
            isPrimary = false,
            isLoading = uiState.isRestoring,
            onClick = onRestoreClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        InfoBanner()
    }
}

// ==========================================
// COMPONENTS
// ==========================================

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {


        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text("Backup & Sync", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text("Keep your health data safe & up to date", fontSize = 13.sp, color = TextGray)
        }


    }
}

@Composable
private fun HeroBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(LightMint)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(0.4f).height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.madicinejar),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(0.6f)) {
            Text(
                "Your Health Data\nis Safe & Synced",
                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black, lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Back up your medicines, family details and more.",
                fontSize = 12.sp, color = TextGray, lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier.width(80.dp).height(3.dp)
                    .clip(RoundedCornerShape(2.dp)).background(PrimaryGreen)
            )
        }
    }
}

@Composable
private fun AutomaticBackupCard(isEnabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Color.White).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(LightMint),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Sync, null, tint = PrimaryGreen)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text("Automatic Backup", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text("Back up your data automatically whenever changes are made.", fontSize = 12.sp, color = TextGray, lineHeight = 16.sp)
        }

        Spacer(modifier = Modifier.width(12.dp))

        CustomSwitch(checked = isEnabled, onCheckedChange = onToggle)
    }
}

@Composable
private fun CloudStorageCard(isConnected: Boolean, onConnectClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Color.White).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(LightMint),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.CloudDone, null, tint = PrimaryGreen)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text("Cloud Storage", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Connected to your Google account", fontSize = 12.sp, color = TextGray)
            }
        }

        // Status Pill (Clickable to toggle state for demo purposes)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isConnected) LightMint.copy(alpha = 0.6f) else Color.LightGray.copy(alpha = 0.5f))
                .clickable { onConnectClick() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isConnected) {
                    Icon(
                        painter = painterResource(R.drawable.google),
                        contentDescription = "",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(10.dp))
                }
                Text(
                    text = if (isConnected) "Connected" else "Not Connected",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )
            }
        }
    }
}

@Composable
private fun LastBackupCard(lastBackupTime: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(LightMint.copy(alpha = 0.5f)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.History, null, tint = PrimaryGreen)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text("Last Successful Backup", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text(lastBackupTime, fontSize = 13.sp, color = TextGray)
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isPrimary: Boolean,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = if (isPrimary) PrimaryGreen else Color.White
    val contentColor = if (isPrimary) Color.White else PrimaryGreen
    val borderModifier = if (isPrimary) Modifier else Modifier.border(1.5.dp, OutlineGreen, RoundedCornerShape(20.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(borderModifier)
            .background(bgColor)
            .clickable(enabled = !isLoading) { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = contentColor, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(28.dp))
        }

        Spacer(modifier = Modifier.width(16.dp))

        Box(modifier = Modifier.width(1.dp).height(32.dp).background(contentColor.copy(alpha = 0.3f)))

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = contentColor)
            Text(subtitle, fontSize = 12.sp, color = contentColor.copy(alpha = 0.8f))
        }

        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = contentColor, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun InfoBanner() {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(LightMint).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(24.dp).clip(CircleShape).background(PrimaryGreen),
            contentAlignment = Alignment.Center
        ) {
            Text("i", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "Your data is encrypted and only accessible with your account.",
            fontSize = 12.sp, color = TextDark, lineHeight = 16.sp,
            modifier = Modifier.weight(1f)
        )

    }
}

@Composable
private fun CustomSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val trackColor = if (checked) PrimaryGreen else Color.LightGray
    val thumbOffset = if (checked) 30.dp else 0.dp

    Box(
        modifier = Modifier
            .width(64.dp).height(34.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(trackColor)
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (checked) "ON" else "OFF",
            color = if (checked) Color.White else TextGray,
            fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = if (checked) 10.dp else 0.dp, end = if (checked) 0.dp else 10.dp)
                .align(if (checked) Alignment.CenterStart else Alignment.CenterEnd)
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(30.dp).clip(CircleShape).background(Color.White)
        )
    }
}

// ==========================================
// PREVIEW
// ==========================================
@Preview(showBackground = true, device = "id:pixel_5", name = "Backup & Sync Screen")
@Composable
fun PreviewBackupSyncScreen() {
    MaterialTheme {
        // Use the Stateless UI for the preview
        BackupSyncContent(
            uiState = BackupSyncUiState(
                isAutoBackupEnabled = true,
                isGoogleAccountConnected = true,
                lastBackupTime = "14 Dec 2026 • 10:15 AM"
            )
        )
    }
}