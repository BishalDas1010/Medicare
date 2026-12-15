package com.example.madicare.Setting.settings.backupAndSync

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Download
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
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.madicare.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

private val BgMint = Color(0xFFF3F8F4)
private val PrimaryGreen = Color(0xFF176B40)
private val LightMint = Color(0xFFE4F2E8)
private val TextDark = Color(0xFF1E2922)
private val TextGray = Color(0xFF6E7B73)
private val OutlineGreen = Color(0xFF176B40)

@Composable
fun BackupSyncRoute(
    viewModel: BackupSyncViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    BackupSyncContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onAutoBackupToggle = { enabled -> viewModel.toggleAutoBackup(context, enabled) },
        onBackupNowClick = viewModel::backupNow,
        onRestoreClick = viewModel::restoreData,
        onGoogleSignInClick = {
            launchGoogleSignIn(
                context = context,
                onSuccess = { idToken -> viewModel.signInWithGoogle(idToken) },
                onError = { err -> Toast.makeText(context, err, Toast.LENGTH_SHORT).show() }
            )
        },
        onSendEmailMagicLink = viewModel::sendEmailMagicLink,
        onSignOut = { viewModel.signOut(context) },
        onOpenEmailInput = { viewModel.setShowEmailInputDialog(true) },
        onCloseEmailInput = { viewModel.setShowEmailInputDialog(false) },
        onCloseEmailLinkSent = { viewModel.setShowEmailLinkSentDialog(false) }
    )
}

@Composable
fun BackupSyncContent(
    uiState: BackupSyncUiState,
    onBackClick: () -> Unit = {},
    onAutoBackupToggle: (Boolean) -> Unit = {},
    onBackupNowClick: () -> Unit = {},
    onRestoreClick: () -> Unit = {},
    onGoogleSignInClick: () -> Unit = {},
    onSendEmailMagicLink: (String) -> Unit = {},
    onSignOut: () -> Unit = {},
    onOpenEmailInput: () -> Unit = {},
    onCloseEmailInput: () -> Unit = {},
    onCloseEmailLinkSent: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMint)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 40.dp)
    ) {
        TopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(24.dp))

        HeroBanner()

        Spacer(modifier = Modifier.height(20.dp))

        if (!uiState.isUserSignedIn) {
            // GUEST MODE VIEW WITH TWO AUTH METHODS: GOOGLE & MAGIC LINK
            GuestModeIntroCard(
                isLoading = uiState.isAuthLoading,
                onGoogleSignInClick = onGoogleSignInClick,
                onOpenEmailInput = onOpenEmailInput
            )
        } else {
            // AUTHENTICATED USER VIEW
            CloudStorageCard(
                isSignedIn = uiState.isUserSignedIn,
                userEmail = uiState.userEmail,
                onSignOut = onSignOut
            )

            Spacer(modifier = Modifier.height(12.dp))

            AutomaticBackupCard(
                isEnabled = uiState.isAutoBackupEnabled,
                onToggle = onAutoBackupToggle
            )

            Spacer(modifier = Modifier.height(12.dp))

            LastBackupCard(lastBackupTime = uiState.lastBackupTime)

            Spacer(modifier = Modifier.height(24.dp))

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
        }

        if (uiState.progressMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = LightMint),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = PrimaryGreen,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = uiState.progressMessage,
                        color = TextDark,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        InfoBanner()
    }

    if (uiState.showEmailInputDialog) {
        EmailInputDialog(
            isLoading = uiState.isAuthLoading,
            onDismiss = onCloseEmailInput,
            onSendLink = onSendEmailMagicLink
        )
    }

    if (uiState.showEmailLinkSentDialog) {
        EmailLinkSentConfirmationDialog(
            email = uiState.emailLinkSentTo ?: "",
            onDismiss = onCloseEmailLinkSent
        )
    }
}

@Composable
private fun TopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextDark
            )
        }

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
                "Back up your medicines, family details and health records securely.",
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
private fun GuestModeIntroCard(
    isLoading: Boolean,
    onGoogleSignInClick: () -> Unit,
    onOpenEmailInput: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(LightMint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = PrimaryGreen)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Offline-First Guest Mode", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Your data is stored locally in encrypted database", fontSize = 12.sp, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Madicare works fully offline. You can continue as guest or sign in using one of the methods below to enable Cloud Backup & Sync.",
                fontSize = 13.sp,
                color = TextDark,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // METHOD 1: CONTINUE WITH GOOGLE
            Button(
                onClick = onGoogleSignInClick,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(
                        painter = painterResource(R.drawable.google),
                        contentDescription = "Google Logo",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Continue with Google", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // METHOD 2: CONTINUE WITH EMAIL (MAGIC LINK)
            OutlinedButton(
                onClick = onOpenEmailInput,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                border = ButtonDefaults.outlinedButtonBorder(enabled = !isLoading).copy(brush = androidx.compose.ui.graphics.SolidColor(PrimaryGreen)),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Filled.Email, contentDescription = "Email Icon", tint = PrimaryGreen)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Continue with Email (Passwordless Link)", fontSize = 14.sp, color = PrimaryGreen, fontWeight = FontWeight.Bold)
            }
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
            Text("Back up your data automatically in background.", fontSize = 12.sp, color = TextGray, lineHeight = 16.sp)
        }

        Spacer(modifier = Modifier.width(12.dp))

        CustomSwitch(checked = isEnabled, onCheckedChange = onToggle)
    }
}

@Composable
private fun CloudStorageCard(
    isSignedIn: Boolean,
    userEmail: String?,
    onSignOut: () -> Unit
) {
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
            Text("Cloud Account", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text(
                text = if (isSignedIn && !userEmail.isNullOrBlank()) userEmail else "Not signed in (Guest mode)",
                fontSize = 12.sp,
                color = TextGray
            )
        }

        if (isSignedIn) {
            IconButton(onClick = onSignOut) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = Color.Red)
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
            text = "Your health data is stored locally in Room database and backed up to cloud securely when signed in.",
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

@Composable
private fun EmailInputDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSendLink: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Continue with Email", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "We will send a passwordless magic link to your email address. Tap the link in your email to sign in.",
                    fontSize = 13.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    placeholder = { Text("name@example.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSendLink(email) },
                enabled = !isLoading && email.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Send Magic Link")
                }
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
private fun EmailLinkSentConfirmationDialog(
    email: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(LightMint),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MarkEmailRead, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(32.dp))
            }
        },
        title = { Text("Check Your Email", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "We sent a passwordless sign-in link to:",
                    fontSize = 13.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = email,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Click the magic link in your email app. Madicare will automatically complete sign in and migrate your guest data.",
                    fontSize = 12.sp,
                    color = TextDark,
                    lineHeight = 16.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    try {
                        val intent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_EMAIL)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        Toast.makeText(context, "Please open your email app.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Open Email App")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = TextGray)
            }
        }
    )
}

private tailrec fun Context.findActivity(): androidx.activity.ComponentActivity? = when (this) {
    is androidx.activity.ComponentActivity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun launchGoogleSignIn(
    context: Context,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val webClientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        "YOUR_GOOGLE_WEB_CLIENT_ID.apps.googleusercontent.com"
    }

    if (webClientId.contains("YOUR_GOOGLE_WEB_CLIENT_ID")) {
        onError("Google Sign-In Web Client ID is not configured in strings.xml yet.")
        return
    }

    val activity = context.findActivity()
    if (activity == null) {
        onError("Activity context unavailable.")
        return
    }

    val credentialManager = CredentialManager.create(activity)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(webClientId)
        .setAutoSelectEnabled(false)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    activity.lifecycleScope.launch {
        try {
            val result = credentialManager.getCredential(context = activity, request = request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            onSuccess(googleIdTokenCredential.idToken)
        } catch (e: androidx.credentials.exceptions.GetCredentialCancellationException) {
            onError("Google Sign-In was cancelled.")
        } catch (e: androidx.credentials.exceptions.NoCredentialException) {
            onError("No Google Account found on device or SHA-1 missing in Firebase Console. Use Passwordless Email link!")
        } catch (e: GetCredentialException) {
            e.printStackTrace()
            val msg = e.localizedMessage ?: e.message ?: ""
            if (msg.contains("16") || msg.contains("No credential") || msg.contains("matching credential")) {
                onError("No Google Account found on device or SHA-1 missing in Firebase Console. Use Passwordless Email link!")
            } else {
                onError("Google Sign-In failed: $msg")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            onError("Google Sign-In error: ${e.localizedMessage}")
        }
    }
}

@Preview(showBackground = true, device = "id:pixel_5", name = "Backup & Sync Screen")
@Composable
fun PreviewBackupSyncScreen() {
    MaterialTheme {
        BackupSyncContent(
            uiState = BackupSyncUiState(
                isAutoBackupEnabled = true,
                isUserSignedIn = true,
                userEmail = "user@example.com",
                lastBackupTime = "14 Dec 2026 • 10:15 AM"
            )
        )
    }
}
