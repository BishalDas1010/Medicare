package com.example.madicare.UI

import android.app.Activity
import android.content.Context
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.lifecycleScope
import com.example.madicare.R
import com.example.madicare.auth.presentation.AuthUiState
import com.example.madicare.auth.presentation.AuthViewModel
import com.example.madicare.ui.theme.*
import com.example.madicare.util.safePainterResource
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

private enum class AuthScreenMode {
    LOGIN,
    SIGN_UP,
    FORGOT_PASSWORD
}

// ---------------------------------------------------------------
// 1. Stateful entry point (uses Hilt). Not previewable.
// ---------------------------------------------------------------
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onSkip: () -> Unit = {},
    onNavigateToEmailLinkSent: (String) -> Unit = {},
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var mode by remember { mutableStateOf(AuthScreenMode.LOGIN) }

    // Handle Auth UI States
    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.Success -> {
                Toast.makeText(
                    context,
                    "Welcome ${state.user.displayName ?: state.user.email ?: "User"}!",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.resetUiState()
                onLoginSuccess()
            }
            is AuthUiState.EmailLinkSent -> {
                Toast.makeText(context, "Sign-in link sent to ${state.email}", Toast.LENGTH_LONG).show()
                viewModel.resetUiState()
                onNavigateToEmailLinkSent(state.email)
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetUiState()
            }
            is AuthUiState.PasswordResetSent -> {
                Toast.makeText(context, "Password reset link sent! Check your inbox.", Toast.LENGTH_LONG).show()
                viewModel.resetUiState()
                mode = AuthScreenMode.LOGIN
            }
            is AuthUiState.AccountCollision -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
            }
            else -> {}
        }
    }

    LoginScreenContent(
        uiState = uiState,
        mode = mode,
        onModeChange = { mode = it },
        onSignInWithEmail = { email, password -> viewModel.signInWithEmail(email, password) },
        onSkipGuest = {
            viewModel.signInAnonymously()
            onSkip()
        },
        onGoogleSignInClick = {
            launchGoogleSignIn(
                context = context,
                onSuccess = { idToken -> viewModel.signInWithGoogle(idToken) },
                onError = { error -> Toast.makeText(context, error, Toast.LENGTH_SHORT).show() }
            )
        },
        onFacebookSignInClick = {
            launchFacebookLogin(
                context = context,
                onSuccess = { accessToken -> viewModel.signInWithFacebook(accessToken) },
                onError = { error -> Toast.makeText(context, error, Toast.LENGTH_SHORT).show() }
            )
        },
        onSignUp = { email, _, _ -> viewModel.sendSignInLink(email) },
        onSendResetLink = { email -> viewModel.sendPasswordReset(email) }
    )
}

// ---------------------------------------------------------------
// 2. Stateless content. Previewable — no Hilt, no ViewModel.
// ---------------------------------------------------------------
@Composable
private fun LoginScreenContent(
    uiState: AuthUiState,
    mode: AuthScreenMode,
    onModeChange: (AuthScreenMode) -> Unit,
    onSignInWithEmail: (String, String) -> Unit,
    onSkipGuest: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onFacebookSignInClick: () -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onSendResetLink: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (mode) {
            AuthScreenMode.LOGIN -> LoginFormContent(
                onSignInWithEmail = onSignInWithEmail,
                onSkipGuest = onSkipGuest,
                onGoogleSignInClick = onGoogleSignInClick,
                onFacebookSignInClick = onFacebookSignInClick,
                onNavigateToSignUp = { onModeChange(AuthScreenMode.SIGN_UP) },
                onNavigateToForgotPassword = { onModeChange(AuthScreenMode.FORGOT_PASSWORD) }
            )
            AuthScreenMode.SIGN_UP -> SignUpFormContent(
                onSignUp = onSignUp,
                onNavigateToLogin = { onModeChange(AuthScreenMode.LOGIN) }
            )
            AuthScreenMode.FORGOT_PASSWORD -> Forgetpassword(
                onBackClick = { onModeChange(AuthScreenMode.LOGIN) },
                onSendResetLink = onSendResetLink
            )
        }

        if (uiState is AuthUiState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF16A34A))
            }
        }
    }
}

@Composable
private fun LoginFormContent(
    onSignInWithEmail: (String, String) -> Unit,
    onSkipGuest: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onFacebookSignInClick: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToForgotPassword: () -> Unit
) {
    var showEmailForm by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val primaryGreen = Color(0xFF16A34A)

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        if (!showEmailForm) {
            // --- NEW LANDING PAGE DESIGN ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(80.dp))

                // Medical Logo (Heart with Cross)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(100.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Logo Background",
                        tint = primaryGreen,
                        modifier = Modifier.size(90.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Cross",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Welcome Back!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Sign in to continue with MediCare",
                    fontSize = 14.sp,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Continue with Google
                LoginOptionButton(text = "Continue with Google", onClick = onGoogleSignInClick) {
                    Icon(
                        painter = safePainterResource(R.drawable.google, R.drawable.google),
                        contentDescription = "Google",
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Continue with Email
                LoginOptionButton(text = "Continue with Email", onClick = { showEmailForm = true }) {
                    Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF424242))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Continue with as gust
                LoginOptionButton(text = "Continue as Guest", onClick = onFacebookSignInClick) {
                    Icon(Icons.Default.Phone, contentDescription = "Phone", tint = Color(0xFF424242))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Divider "or"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE0E0E0))
                    Text(
                        text = "or",
                        color = TextGray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE0E0E0))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Log In Button
                Button(
                    onClick = { showEmailForm = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(text = "Log In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Sign Up Link
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Don't have an account? ", color = TextGray, fontSize = 14.sp)
                    Text(
                        "Sign Up",
                        color = primaryGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToSignUp() }
                    )
                }

                Spacer(modifier = Modifier.height(160.dp)) // Space for bottom wave
            }

            // Bottom Wave Graphic
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .align(Alignment.BottomCenter)
            ) {
                val path = Path().apply {
                    moveTo(0f, 60f)
                    cubicTo(
                        size.width * 0.3f, 0f,
                        size.width * 0.7f, 120f,
                        size.width, 60f
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path = path, color = Color(0xFFE8F5E9))
            }

        } else {
            // --- EMAIL / PASSWORD FORM (Triggered by Email or Log In buttons) ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Back button
                IconButton(
                    onClick = { showEmailForm = false },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFF5F5F5), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Welcome Back",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
                Text(
                    text = "Sign in with your email",
                    fontSize = 16.sp,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                CustomTextField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "yourname@example.com",
                    keyboardType = KeyboardType.Email
                )

                CustomTextField(
                    label = "Password",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "********",
                    isPassword = true,
                    isPasswordVisible = passwordVisible,
                    onVisibilityToggle = { passwordVisible = !passwordVisible }
                )

                Text(
                    text = "Forgot Password?",
                    color = primaryGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable { onNavigateToForgotPassword() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onSignInWithEmail(email, password) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(text = "Sign In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onSkipGuest,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, Color(0xFFE0E0E0))
                ) {
                    Text(
                        text = "Continue as Guest",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryGreen
                    )
                }
            }
        }
    }
}

@Composable
fun LoginOptionButton(
    text: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                iconContent()
            }
            Text(
                text = text,
                modifier = Modifier.align(Alignment.Center),
                color = Color.Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun SignUpFormContent(
    onSignUp: (String, String, String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Create Account",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black
        )
        Text(
            text = "Join MediCare and take\ncontrol of your health.",
            fontSize = 14.sp,
            color = TextGray,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        CustomTextField(
            label = "Full Name",
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Bishal Das"
        )

        CustomTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "bishal@example.com",
            keyboardType = KeyboardType.Email
        )

        CustomTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            placeholder = "********",
            isPassword = true,
            isPasswordVisible = passwordVisible,
            onVisibilityToggle = { passwordVisible = !passwordVisible }
        )

        CustomTextField(
            label = "Confirm Password",
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "********",
            isPassword = true,
            isPasswordVisible = passwordVisible,
            onVisibilityToggle = { passwordVisible = !passwordVisible }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = termsAccepted,
                onCheckedChange = { termsAccepted = it },
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF16A34A)),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buildAnnotatedString {
                    append("I agree to the ")
                    withStyle(style = SpanStyle(color = Color(0xFF16A34A), fontWeight = FontWeight.Medium)) {
                        append("Terms & Privacy Policy")
                    }
                },
                fontSize = 12.sp,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (!termsAccepted) {
                    Toast.makeText(context, "Please accept the Terms & Privacy Policy.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (password != confirmPassword) {
                    Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                onSignUp(email, password, fullName)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Sign Up", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Already have an account? ", color = TextGray, fontSize = 14.sp)
            Text(
                "Sign In",
                color = Color(0xFF16A34A),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
    }
}

// --- Helper Functions for Google & Facebook Login ---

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

    val credentialManager = CredentialManager.create(context)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(webClientId)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    (context as? Activity)?.let { activity ->
        activity.lifecycleScopeLaunch {
            try {
                val result = credentialManager.getCredential(context = activity, request = request)
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                onSuccess(googleIdTokenCredential.idToken)
            } catch (e: GetCredentialException) {
                onError("Google Sign-In cancelled or failed: ${e.message}")
            } catch (e: Exception) {
                onError("Google Sign-In error: ${e.localizedMessage}")
            }
        }
    } ?: onError("Activity context unavailable.")
}

private fun launchFacebookLogin(
    context: Context,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val activity = context as? Activity
    if (activity == null) {
        onError("Activity context unavailable for Facebook login.")
        return
    }

    val appID = try {
        context.getString(R.string.facebook_app_id)
    } catch (_: Exception) {
        "YOUR_FACEBOOK_APP_ID"
    }

    if (appID.contains("YOUR_FACEBOOK_APP_ID")) {
        onError("Facebook App ID is not configured in strings.xml yet.")
        return
    }

    val callbackManager = CallbackManager.Factory.create()
    LoginManager.getInstance().registerCallback(
        callbackManager,
        object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) {
                onSuccess(result.accessToken.token)
            }

            override fun onCancel() {
                onError("Facebook login cancelled.")
            }

            override fun onError(error: FacebookException) {
                onError(error.localizedMessage ?: "Facebook login failed.")
            }
        }
    )
    LoginManager.getInstance().logInWithReadPermissions(activity, listOf("email", "public_profile"))
}

private fun Activity.lifecycleScopeLaunch(block: suspend () -> Unit) {
    if (this is ComponentActivity) {
        lifecycleScopeLaunchHelper(this, block)
    }
}

private fun lifecycleScopeLaunchHelper(activity: ComponentActivity, block: suspend () -> Unit) {
    activity.lifecycleScope.launch { block() }
}

// --- Reusable Components ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onVisibilityToggle: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextGray, fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            singleLine = true,
            visualTransformation = if (isPassword && !isPasswordVisible)
                PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { onVisibilityToggle?.invoke() }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.Visibility
                            else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Password Visibility",
                            tint = TextGray
                        )
                    }
                }
            } else null
        )
    }
}

@Composable
fun Forgetpassword(
    onBackClick: () -> Unit = {},
    onSendResetLink: (String) -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    val primaryGreen = Color(0xFF16A34A)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp)
            .padding(top = 50.dp, bottom = 30.dp)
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

        Spacer(modifier = Modifier.height(35.dp))

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(30.dp))
                .fillMaxWidth()
                .background(Color(0xFFEAF7EF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.LockReset,
                contentDescription = "Reset Password",
                tint = primaryGreen,
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "Forgot Password?",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Don't worry! Enter your registered email address and we'll send you a link to reset your password.",
            fontSize = 16.sp,
            lineHeight = 25.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = "Email Address",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("example@gmail.com", color = TextGray)
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Email,
                    contentDescription = null,
                    tint = TextGray
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryGreen,
                unfocusedBorderColor = Color(0xFFDCE3E8),
                focusedContainerColor = Color(0xFFF8FAFA),
                unfocusedContainerColor = Color(0xFFF8FAFA)
            )
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {
                if (email.isNotBlank()) {
                    onSendResetLink(email.trim())
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryGreen)
        ) {
            Text(
                text = "Send Reset Link  →",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Remember your password? ", color = TextGray, fontSize = 14.sp)
            Text(
                "Sign In",
                color = primaryGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onBackClick() }
            )
        }
    }
}

// ---------------------------------------------------------------
// 3. Previews
// ---------------------------------------------------------------
@Preview(showBackground = true, name = "Login Screen", showSystemUi = true)
@Composable
private fun PreviewLoginScreen() {
    MaterialTheme {
        LoginFormContent(
            onSignInWithEmail = { _, _ -> },
            onSkipGuest = {},
            onGoogleSignInClick = {},
            onFacebookSignInClick = {},
            onNavigateToSignUp = {},
            onNavigateToForgotPassword = {}
        )
    }
}

@Preview(showBackground = true, name = "Sign Up Screen", showSystemUi = true)
@Composable
private fun PreviewSignUpScreen() {
    MaterialTheme {
        SignUpFormContent(
            onSignUp = { _, _, _ -> },
            onNavigateToLogin = {}
        )
    }
}

@Preview(showBackground = true, name = "Forgot Password Screen", showSystemUi = true)
@Composable
private fun PreviewForgotPasswordScreen() {
    MaterialTheme {
        Forgetpassword(
            onBackClick = {},
            onSendResetLink = {}
        )
    }
}