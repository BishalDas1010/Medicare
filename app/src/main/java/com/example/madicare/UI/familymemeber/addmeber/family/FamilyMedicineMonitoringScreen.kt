package com.example.madicare.UI.familymemeber.addmeber.family

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.madicare.DATABASE.medicine_details
import java.text.SimpleDateFormat
import java.util.*

private val BgMint = Color(0xFFF3F8F4)
private val PrimaryGreen = Color(0xFF176B40)
private val LightMint = Color(0xFFE4F2E8)
private val TextDark = Color(0xFF1E2922)
private val TextGray = Color(0xFF6E7B73)
private val AccentRed = Color(0xFFD32F2F)
private val AccentOrange = Color(0xFFED6C02)

@Composable
fun FamilyMedicineMonitoringRoute(
    viewModel: FamilyMedicineViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    FamilyMedicineMonitoringScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onMarkDose = { medId, logId, status -> viewModel.markDose(medId, logId, status) },
        onPermissionsClick = { viewModel.setPermissionsDialogVisible(true) },
        onDismissDialog = { viewModel.setPermissionsDialogVisible(false) },
        onSavePermissions = { uid, vMeds, vHist, alerts, mMeds, eProf ->
            viewModel.updatePermissions(uid, vMeds, vHist, alerts, mMeds, eProf)
        }
    )
}

@Composable
fun FamilyMedicineMonitoringScreen(
    uiState: FamilyMedicineUiState,
    onBackClick: () -> Unit,
    onMarkDose: (Long, String, String) -> Unit,
    onPermissionsClick: () -> Unit,
    onDismissDialog: () -> Unit,
    onSavePermissions: (String, Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit
) {
    if (uiState.showPermissionsDialog) {
        FamilyPermissionsDialog(
            profileName = uiState.profile?.let { "${it.person_Frist_nameval} ${it.person_Last_name}" } ?: "Member",
            onDismiss = onDismissDialog,
            onSave = onSavePermissions
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMint)
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 40.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Medicine Monitoring", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Text(
                    uiState.profile?.let { "${it.person_Frist_nameval} ${it.person_Last_name}" } ?: "Family Member",
                    fontSize = 13.sp,
                    color = TextGray
                )
            }
            IconButton(
                onClick = onPermissionsClick,
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White)
            ) {
                Icon(Icons.Filled.Security, contentDescription = "Permissions", tint = PrimaryGreen)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Adherence Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Today's Adherence", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${uiState.adherencePercentage}%", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Box(
                        modifier = Modifier.size(60.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AdherenceMetricItem("Taken", uiState.takenCount.toString(), Color.White)
                    AdherenceMetricItem("Pending", uiState.pendingCount.toString(), Color.White)
                    AdherenceMetricItem("Missed", uiState.missedCount.toString(), Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Medicine Schedule", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.medicines.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No medicines scheduled for this member.", color = TextGray, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(uiState.medicines) { med ->
                    val doseLog = uiState.doseLogs.find { it.medicineId == med.mediId }
                    MedicineTimelineCard(medicine = med, doseStatus = doseLog?.status ?: "PENDING", onMarkTaken = {
                        onMarkDose(med.mediId, doseLog?.doseLogId ?: UUID.randomUUID().toString(), "TAKEN")
                    }, onMarkSkipped = {
                        onMarkDose(med.mediId, doseLog?.doseLogId ?: UUID.randomUUID().toString(), "SKIPPED")
                    })
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        val syncDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(uiState.lastSyncTime))
        Text("Last synchronized: $syncDate", fontSize = 11.sp, color = TextGray, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun AdherenceMetricItem(label: String, value: String, textColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
        Text(label, fontSize = 12.sp, color = textColor.copy(alpha = 0.8f))
    }
}

@Composable
private fun MedicineTimelineCard(
    medicine: medicine_details,
    doseStatus: String,
    onMarkTaken: () -> Unit,
    onMarkSkipped: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(medicine.medicineName ?: "Medicine", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(2.dp))
                Text("${medicine.strength ?: ""} • ${medicine.dosePerTime}", fontSize = 13.sp, color = TextGray)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Scheduled: ${medicine.time}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PrimaryGreen)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                val statusColor = when (doseStatus) {
                    "TAKEN" -> PrimaryGreen
                    "MISSED" -> AccentRed
                    "SKIPPED" -> AccentOrange
                    else -> TextGray
                }
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = doseStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (doseStatus != "TAKEN") {
                        Button(
                            onClick = onMarkTaken,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("Take", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilyPermissionsDialog(
    profileName: String,
    onDismiss: () -> Unit,
    onSave: (String, Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit
) {
    var canViewMeds by remember { mutableStateOf(true) }
    var canViewHist by remember { mutableStateOf(true) }
    var canReceiveAlerts by remember { mutableStateOf(true) }
    var canManageMeds by remember { mutableStateOf(false) }
    var canEditProf by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Permissions for $profileName", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Configure what caregivers can monitor and manage:", fontSize = 13.sp, color = TextGray)
                Spacer(modifier = Modifier.height(4.dp))
                PermissionToggleRow("View Medicines", canViewMeds) { canViewMeds = it }
                PermissionToggleRow("View Dose History", canViewHist) { canViewHist = it }
                PermissionToggleRow("Receive Missed Alerts", canReceiveAlerts) { canReceiveAlerts = it }
                PermissionToggleRow("Manage Medicines", canManageMeds) { canManageMeds = it }
                PermissionToggleRow("Edit Profile", canEditProf) { canEditProf = it }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave("caregiver_uid", canViewMeds, canViewHist, canReceiveAlerts, canManageMeds, canEditProf) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Save Permissions")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextGray)
            }
        }
    )
}

@Composable
private fun PermissionToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, color = TextDark)
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen, checkedTrackColor = LightMint))
    }
}
