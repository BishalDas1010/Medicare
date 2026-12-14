package com.example.madicare.UI.permissions

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madicare.ui.theme.*

@Composable
fun PermissionScreen(
    onPermissionsHandled: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Permissions Required",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextMain
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "To ensure reminders, exact alarms, and notifications work properly, please allow the required permissions:",
            fontSize = 14.sp,
            color = TextSub,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        PermissionItem("• Notifications: For pill reminders and alerts")
        PermissionItem("• Exact Alarms: For precise medication timing")
        PermissionItem("• Camera / Storage: For prescriptions and profile")
        PermissionItem("• Internet State: For syncing and cloud backup")

        Spacer(Modifier.height(36.dp))

        Button(
            onClick = onPermissionsHandled,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Allow Permissions", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onPermissionsHandled,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Maybe Later", fontSize = 16.sp, color = TextSub)
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }
        ) {
            Text("Open App Settings", color = PrimaryGreen, fontSize = 13.sp)
        }
    }
}

@Composable
fun PermissionItem(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(text, fontSize = 13.sp, color = TextMain)
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "id:pixel_5",
    name = "Permission Screen"
)
@Composable
fun PreviewPermissionScreen() {
    MaterialTheme {
        PermissionScreen(onPermissionsHandled = {})
    }
}

@Preview(
    showBackground = true,
    device = "id:pixel_5",
    name = "Permission Items"
)
@Composable
fun PreviewPermissionItems() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ScreenBg)
                .padding(16.dp)
        ) {
            PermissionItem("• Notifications: For pill reminders and alerts")
            PermissionItem("• Exact Alarms: For precise medication timing")
            PermissionItem("• Camera / Storage: For prescriptions and profile")
            PermissionItem("• Internet State: For syncing and cloud backup")
        }
    }
}