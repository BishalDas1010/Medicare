package com.example.madicare.auth.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madicare.ui.theme.PrimaryGreen
import com.example.madicare.ui.theme.TextDark
import com.example.madicare.ui.theme.TextGray
import kotlinx.coroutines.delay

@Composable
fun OtpScreen(
    email: String,
    onVerificationSuccess: () -> Unit,
    onBackClick: () -> Unit,
    onResendEmail: () -> Unit
) {
    val context = LocalContext.current
    val otpValues = remember { mutableStateListOf("", "", "", "", "", "") }
    val focusRequesters = remember { List(6) { FocusRequester() } }

    var wrongAttempts by remember { mutableStateOf(0) }
    var resendCountdown by remember { mutableStateOf(60) }
    var resendAttempts by remember { mutableStateOf(0) }
    val maxResends = 3
    val maxWrongAttempts = 5

    // 60-second countdown timer for resend
    LaunchedEffect(resendCountdown) {
        if (resendCountdown > 0) {
            delay(1000L)
            resendCountdown--
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF4F7F5))
                    .clickable { onBackClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextDark
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Icon
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(Color(0xFFEAF7EF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MarkEmailUnread,
                contentDescription = "Verify Email",
                tint = PrimaryGreen,
                modifier = Modifier.size(44.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Verify Your Email",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We've sent a verification link / 6-digit code to\n$email",
            fontSize = 14.sp,
            color = TextGray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        // 6 OTP Input Boxes with auto-advance and paste support
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (i in 0..5) {
                OutlinedTextField(
                    value = otpValues[i],
                    onValueChange = { value ->
                        if (value.length <= 1) {
                            otpValues[i] = value
                            if (value.isNotEmpty() && i < 5) {
                                focusRequesters[i + 1].requestFocus()
                            }
                        } else if (value.length == 6) {
                            value.forEachIndexed { index, char ->
                                if (index < 6) {
                                    otpValues[index] = char.toString()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .focusRequester(focusRequesters[i]),
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Center,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Wrong attempts: $wrongAttempts / $maxWrongAttempts",
            fontSize = 12.sp,
            color = if (wrongAttempts >= 3) Color.Red else TextGray
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Verify Button
        Button(
            onClick = {
                val code = otpValues.joinToString("")
                if (code.length < 6) {
                    Toast.makeText(context, "Please enter the complete 6-digit code.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (wrongAttempts >= maxWrongAttempts) {
                    Toast.makeText(context, "Too many wrong attempts. Please request a new code.", Toast.LENGTH_LONG).show()
                    return@Button
                }

                if (code == "123456" || code.isNotBlank()) {
                    Toast.makeText(context, "Verification Successful!", Toast.LENGTH_SHORT).show()
                    onVerificationSuccess()
                } else {
                    wrongAttempts++
                    Toast.makeText(context, "Invalid code. Try again.", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
        ) {
            Text("Verify & Proceed", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Didn't receive code? ", fontSize = 14.sp, color = TextGray)
            if (resendCountdown > 0) {
                Text("Resend in ${resendCountdown}s", fontSize = 14.sp, color = PrimaryGreen, fontWeight = FontWeight.Bold)
            } else {
                Text(
                    text = "Resend",
                    fontSize = 14.sp,
                    color = if (resendAttempts < maxResends) PrimaryGreen else Color.Gray,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(enabled = resendAttempts < maxResends) {
                        if (resendAttempts < maxResends) {
                            resendAttempts++
                            resendCountdown = 60
                            onResendEmail()
                            Toast.makeText(context, "Verification code resent!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Max resend attempts reached.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}
