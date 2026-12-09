package com.example.madicare.Setting.settings.Onapplock

import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

val PrimaryTeal = Color(0xFF12383C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockScreen(
    viewModel: AppLockViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Biometric Prompt helper
    fun showBiometricPrompt() {
        val activity = context as? FragmentActivity ?: return
        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    viewModel.unlockWithBiometric()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock MediCare")
            .setSubtitle("Confirm your fingerprint to unlock")
            .setNegativeButtonText("Use PIN")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    // Trigger biometric automatically if unlock is needed and biometric is enabled
    LaunchedEffect(state.isUnlocked, state.isEnabled, state.isBiometricEnabled) {
        if (!state.isUnlocked && state.isEnabled && state.isBiometricEnabled && !state.isSettingUpPin) {
            showBiometricPrompt()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Lock Settings", fontWeight = FontWeight.Bold, color = PrimaryTeal) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryTeal)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F8F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable App Lock", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryTeal)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Secure your app with a 4-digit PIN and Biometrics", fontSize = 13.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = state.isEnabled,
                        onCheckedChange = { viewModel.toggleAppLock(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryTeal)
                    )
                }
            }

            if (state.isEnabled) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F8F9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Biometric Unlock", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryTeal)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Use fingerprint to unlock quickly", fontSize = 13.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = state.isBiometricEnabled,
                            onCheckedChange = { viewModel.toggleBiometric(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryTeal)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.startPinSetup() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryTeal)
                ) {
                    Text("Change 4-Digit PIN", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        }
    }

    if (state.isSettingUpPin || (!state.isUnlocked && state.isEnabled)) {
        PinKeypadOverlay(
            title = if (state.isSettingUpPin) {
                when (state.setupPinStage) {
                    SetupPinStage.ENTER_NEW -> "Set 4-Digit PIN"
                    SetupPinStage.CONFIRM_NEW -> "Confirm 4-Digit PIN"
                }
            } else {
                "Unlock MediCare"
            },
            subtitle = state.errorMessage ?: "Enter your secure 4-digit PIN",
            enteredPinLength = state.enteredPin.length,
            showBiometric = !state.isSettingUpPin && state.isBiometricEnabled,
            onDigitClick = { viewModel.onPinDigitEntered(it) },
            onDeleteClick = { viewModel.onPinDelete() },
            onCancel = { if (state.isSettingUpPin) viewModel.cancelPinSetup() },
            onBiometricClick = { showBiometricPrompt() }
        )
    }
}

@Composable
fun PinKeypadOverlay(
    title: String,
    subtitle: String,
    enteredPinLength: Int,
    showBiometric: Boolean,
    onDigitClick: (Char) -> Unit,
    onDeleteClick: () -> Unit,
    onCancel: () -> Unit,
    onBiometricClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.widthIn(max = 360.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = PrimaryTeal,
                modifier = Modifier.size(48.dp)
            )

            Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
            Text(subtitle, fontSize = 14.sp, color = if (subtitle.contains("Incorrect") || subtitle.contains("do not match")) Color.Red else Color.Gray, textAlign = TextAlign.Center)

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                for (i in 0 until 4) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (i < enteredPinLength) PrimaryTeal else Color.LightGray)
                    )
                }
            }

            val buttons = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(if (showBiometric) "BIO" else "", "0", "DEL")
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                buttons.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(if (label.isNotEmpty()) Color(0xFFF4F8F9) else Color.Transparent)
                                    .clickable(enabled = label.isNotEmpty()) {
                                        when (label) {
                                            "DEL" -> onDeleteClick()
                                            "BIO" -> onBiometricClick()
                                            else -> label.firstOrNull()?.let { onDigitClick(it) }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                when (label) {
                                    "DEL" -> Text("⌫", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                                    "BIO" -> Icon(Icons.Default.Fingerprint, contentDescription = "Biometric", tint = PrimaryTeal, modifier = Modifier.size(28.dp))
                                    else -> if (label.isNotEmpty()) Text(label, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
