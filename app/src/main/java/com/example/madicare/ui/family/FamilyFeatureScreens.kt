package com.example.madicare.ui.family

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madicare.UI.ONbording2.PrimaryGreen
import com.example.madicare.data.model.DoseEvent
import com.example.madicare.data.model.FamilyLink

// ==========================================
// 1. FAMILY SCREEN ("I'm tracking" & "Invited")
// ==========================================
@Composable
fun FamilyScreen(
    uiState: FamilyUiState,
    onTabSelected: (Int) -> Unit,
    onAddFamilyMemberClick: () -> Unit,
    onMemberClick: (String) -> Unit,
    onRevokeAccess: (String) -> Unit,
    onRemoveMember: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onCodeDigitChanged: (Int, String) -> Unit,
    onConnectClick: () -> Unit,
    onAcceptInvite: () -> Unit,
    onDismissDialog: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        // Header
        Text(
            text = "Family Health",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp)
        ) {
            TabButton(
                text = "I'm tracking",
                selected = uiState.selectedTab == 0,
                modifier = Modifier.weight(1f)
            ) { onTabSelected(0) }
            TabButton(
                text = "Invited / Sharing",
                selected = uiState.selectedTab == 1,
                modifier = Modifier.weight(1f)
            ) { onTabSelected(1) }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.selectedTab == 0) {
            // I'm tracking (Caregiver view)
            if (uiState.familyLinks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No one connected yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add family members to monitor adherence.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.familyLinks) { link ->
                        FamilyMemberCard(
                            link = link,
                            onClick = { onMemberClick(link.patientUid) },
                            onRemove = { onRemoveMember(link.patientUid) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAddFamilyMemberClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add family member", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else {
            // Invited / Sharing Settings (Patient view - Mom's side)
            InvitedScreenContent(
                uiState = uiState,
                onEmailChanged = onEmailChanged,
                onCodeDigitChanged = onCodeDigitChanged,
                onConnectClick = onConnectClick,
                onStopSharing = onRevokeAccess
            )
        }
    }
}

@Composable
private fun TabButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg = if (selected) PrimaryGreen else Color.Transparent
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = fg)
    }
}

@Composable
private fun FamilyMemberCard(link: FamilyLink, onClick: () -> Unit, onRemove: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(PrimaryGreen.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = link.nickname.take(1).uppercase(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = link.nickname,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Adherence: 95% • Last synced: Just now",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Outlined.Delete, contentDescription = "Remove", tint = Color.Red.copy(alpha = 0.7f))
            }
        }
    }
}

// ==========================================
// 2. ADD FAMILY MEMBER SCREEN (Caregiver)
// ==========================================
@Composable
fun AddFamilyMemberScreen(
    uiState: FamilyUiState,
    onNicknameChanged: (String) -> Unit,
    onGenerateCode: () -> Unit,
    onShareCode: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Family Member", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = uiState.nicknameInput,
            onValueChange = onNicknameChanged,
            label = { Text("Family Member Nickname (e.g. Mom)") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onGenerateCode,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Generate code", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        if (uiState.generatedCode != null) {
            Spacer(modifier = Modifier.height(32.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Share this 6-digit code with your family member", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = uiState.generatedCode,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryGreen,
                        letterSpacing = 6.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Valid for 15 minutes", fontSize = 12.sp, color = Color.Red)

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Invite Code", uiState.generatedCode)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Code copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy")
                        }

                        Button(
                            onClick = onShareCode,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. INVITED SCREEN (Mom's side)
// ==========================================
@Composable
fun InvitedScreen(
    uiState: FamilyUiState,
    onEmailChanged: (String) -> Unit,
    onCodeDigitChanged: (Int, String) -> Unit,
    onConnectClick: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text("Link with Caregiver", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Enter your caregiver's email and the 6-digit code they provided.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = uiState.caregiverEmailInput,
            onValueChange = onEmailChanged,
            label = { Text("Caregiver Email") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("6-Digit Code", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            uiState.codeDigits.forEachIndexed { index, digit ->
                OutlinedTextField(
                    value = digit,
                    onValueChange = { onCodeDigitChanged(index, it) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(48.dp)
                        .height(56.dp),
                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onConnectClick,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Connect", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun InvitedScreenContent(
    uiState: FamilyUiState,
    onEmailChanged: (String) -> Unit,
    onCodeDigitChanged: (Int, String) -> Unit,
    onConnectClick: () -> Unit,
    onStopSharing: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        InvitedScreen(
            uiState = uiState,
            onEmailChanged = onEmailChanged,
            onCodeDigitChanged = onCodeDigitChanged,
            onConnectClick = onConnectClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        val caregiversList = uiState.familyLinks.map { it.nickname.ifBlank { "Caregiver" } }
        SharingSettingsSection(
            caregivers = caregiversList,
            onStopSharing = {
                val link = uiState.familyLinks.firstOrNull()
                if (link != null) {
                    onStopSharing(link.caregiverUid)
                }
            }
        )
    }
}

// ==========================================
// 4. CONFIRM SHARE DIALOG
// ==========================================
@Composable
fun ConfirmShareDialog(
    caregiverName: String,
    onAccept: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Share your medicine reports?", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Allow $caregiverName to view your medicine adherence and reports.")
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("What is shared:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("• Medicine names & schedule times", fontSize = 12.sp)
                        Text("• Taken or missed status", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Private notes are never shared. You can stop sharing at any time.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Accept")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

// ==========================================
// 5. CAREGIVER DETAIL SCREEN (Read-Only)
// ==========================================
@Composable
fun CaregiverDetailScreen(
    patientName: String,
    doseEvents: List<DoseEvent>,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(patientName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("Last synced: Just now", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Adherence Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Weekly Adherence", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(4.dp))
                Text("92%", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Taken: 18", fontSize = 13.sp, color = Color.White)
                    Text("Missed: 2", fontSize = 13.sp, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Today's Doses", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))

        if (doseEvents.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No dose events recorded yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(doseEvents) { event ->
                    DoseEventRow(event)
                }
            }
        }
    }
}

@Composable
private fun DoseEventRow(event: DoseEvent) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(event.medicineName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Scheduled: ${event.scheduledTime}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            val (statusText, statusColor) = when (event.status) {
                "TAKEN" -> "Taken" to PrimaryGreen
                "MISSED" -> "Missed" to Color.Red
                "SKIPPED" -> "Skipped" to Color.Gray
                else -> "Pending" to Color.Yellow
            }

            Surface(
                color = statusColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// ==========================================
// 6. SHARING SETTINGS SECTION (Mom's side)
// ==========================================
@Composable
fun SharingSettingsSection(
    caregivers: List<String>,
    onStopSharing: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Stop Sharing?", fontWeight = FontWeight.Bold) },
            text = { Text("This caregiver will no longer be able to monitor your medicine adherence.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDialog = false
                        onStopSharing()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Stop Sharing")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Active Caregivers", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))

        if (caregivers.isEmpty()) {
            Text("No active caregivers monitoring your data.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            caregivers.forEach { caregiver ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(caregiver, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Monitoring active", fontSize = 12.sp, color = PrimaryGreen)
                        }
                        OutlinedButton(
                            onClick = { showDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Stop sharing")
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================
@Preview(showBackground = true, name = "Family Screen Preview")
@Composable
fun PreviewFamilyScreen() {
    MaterialTheme {
        FamilyScreen(
            uiState = FamilyUiState(
                familyLinks = listOf(
                    FamilyLink(caregiverUid = "1", patientUid = "2", nickname = "Mom", status = "ACCEPTED")
                )
            ),
            onTabSelected = {},
            onAddFamilyMemberClick = {},
            onMemberClick = {},
            onRevokeAccess = {},
            onRemoveMember = {},
            onEmailChanged = {},
            onCodeDigitChanged = { _, _ -> },
            onConnectClick = {},
            onAcceptInvite = {},
            onDismissDialog = {}
        )
    }
}

@Preview(showBackground = true, name = "Add Family Member Preview")
@Composable
fun PreviewAddFamilyMember() {
    MaterialTheme {
        AddFamilyMemberScreen(
            uiState = FamilyUiState(nicknameInput = "Mom", generatedCode = "482910"),
            onNicknameChanged = {},
            onGenerateCode = {},
            onShareCode = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Caregiver Detail Preview")
@Composable
fun PreviewCaregiverDetail() {
    MaterialTheme {
        CaregiverDetailScreen(
            patientName = "Mom",
            doseEvents = listOf(
                DoseEvent(medicineName = "Aspirin", scheduledTime = "8:00 AM", status = "TAKEN"),
                DoseEvent(medicineName = "Metformin", scheduledTime = "1:00 PM", status = "PENDING")
            ),
            onBackClick = {}
        )
    }
}
