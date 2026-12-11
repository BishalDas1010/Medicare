package com.example.madicare.auth.presentation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.madicare.ui.theme.PrimaryGreen
import com.example.madicare.ui.theme.TextDark

/**
 * Reusable dialog asking guest users to create an account when attempting restricted features.
 */
@Composable
fun GuestRestrictionDialog(
    featureName: String,
    onDismiss: () -> Unit,
    onUpgrade: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Account Required",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        },
        text = {
            Text(
                text = "Using $featureName requires a full MediCare account to keep your data safe across devices. Would you like to sign up or log in now?",
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onUpgrade()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Sign Up / Log In")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Maybe Later", color = Color.Gray)
            }
        }
    )
}
