package com.example.madicare.Setting.settings.Profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.madicare.util.safePainterResource
import com.example.madicare.util.ProfileImage
import com.example.madicare.util.saveUriToInternalStorage
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.madicare.R

@Composable
fun MyProfile(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onUpgradeAccountClick: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPhotoPicker by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            val localPath = saveUriToInternalStorage(context, selectedUri)
            if (localPath != null) {
                viewModel.updateProfilePhotoUrl(localPath)
            }
        }
    }

    // Colors matching the design
    val primaryGreen = Color(0xFF267A5B)
    val textColor = Color(0xFF1E1E1E)
    val subTextColor = Color(0xFF757575)
    val bgColor = Color(0xFFF8F9FA)
    val crownColor = Color(0xFFF5A623)
    val logoutBgColor = Color(0xFFFFF0F0)
    val logoutTextColor = Color(0xFFDE3730)

    if (showPhotoPicker) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPhotoPicker = false },
            title = { Text("Choose Profile Photo", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    // 1. Choose from Gallery option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF0F4F8))
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                                showPhotoPicker = false
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Gallery",
                            tint = primaryGreen,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("Choose from Gallery", fontWeight = FontWeight.Bold, color = textColor)
                            Text("Select a photo from your device", fontSize = 12.sp, color = subTextColor)
                        }
                    }

                    // 2. Use Gmail / Google Photo option if available
                    if (!uiState.googlePhotoUrl.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE8F5E9))
                                .clickable {
                                    viewModel.updateProfilePhotoUrl(uiState.googlePhotoUrl)
                                    showPhotoPicker = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileImage(
                                photoUrl = uiState.googlePhotoUrl,
                                photoRes = R.drawable.user,
                                contentDescription = "Gmail Photo",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text("Use Gmail Profile Photo", fontWeight = FontWeight.Bold, color = textColor)
                                Text("Use your signed-in Google picture", fontSize = 12.sp, color = subTextColor)
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text("Or choose an avatar", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = subTextColor)

                    val avatars = listOf(
                        R.drawable.user to "Default User",
                        R.drawable.applogo to "App Logo",
                        R.drawable.bluebotttle to "Blue Bottle",
                        R.drawable.orangebottole to "Orange Bottle",
                        R.drawable.smilingwomanwithphoneandplant to "Illustration"
                    )
                    avatars.forEach { (resId, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.updateProfilePhoto(resId)
                                    showPhotoPicker = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = safePainterResource(resId, R.drawable.user),
                                contentDescription = label,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(16.dp))
                            Text(label, fontWeight = FontWeight.Medium, color = textColor)
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showPhotoPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    MaterialTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = bgColor,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "My Profile",
                            style = TextStyle(
                                color = textColor,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = textColor
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = bgColor,
                        titleContentColor = textColor
                    ),
                    windowInsets = WindowInsets(0, 0, 0, 0)
                )
            }
        ) { innerPadding ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp)
            ) {

                // Profile Image Section
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clickable { showPhotoPicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    // Image container with light green background (matching the illustration)
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        ProfileImage(
                            photoUrl = uiState.profilePhotoUrl,
                            photoRes = uiState.profilePhotoRes,
                            contentDescription = "Profile Picture",
                            modifier = Modifier
                                .padding(2.dp)
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Camera Icon Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 4.dp, end = 4.dp)
                            .size(42.dp)
                            .shadow(elevation = 3.dp, shape = CircleShape)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Change profile picture",
                            tint = primaryGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Name and Email
                Text(
                    text = "${uiState.firstName} ${uiState.lastName}".trim(),
                    style = TextStyle(
                        color = textColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (uiState.isGuest) "Guest User" else uiState.email,
                    style = TextStyle(
                        color = subTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                )

                if (uiState.isGuest) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFF8E1),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Account Status: Guest",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57F17),
                                fontSize = 16.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "You are using MediCare as a guest. Upgrade your account to link your email/phone and preserve your data.",
                                fontSize = 12.sp,
                                color = Color(0xFF5D4037),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = onUpgradeAccountClick,
                                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Upgrade Account", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Menu Items
                ProfileMenuItem(
                    icon = Icons.Outlined.Person,
                    title = "Personal Information",
                    iconTint = primaryGreen
                )
                ProfileMenuItem(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "Health Profile",
                    iconTint = primaryGreen
                )
                ProfileMenuItem(
                    icon = Icons.Outlined.Link,
                    title = "Connected Devices",
                    iconTint = primaryGreen
                )
                ProfileMenuItem(
                    icon = Icons.Outlined.WorkspacePremium,
                    title = "Manage Subscription",
                    subtitle = "Premium Active",
                    iconTint = crownColor
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Log Out Button
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = logoutBgColor,
                        contentColor = logoutTextColor
                    ),
                    shape = RoundedCornerShape(50), // Pill shape
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = "Log Out",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showLogoutDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to log out of your account?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.signOut {
                            onLogout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = logoutTextColor)
                ) {
                    Text("Log Out", color = Color.White)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = subTextColor)
                }
            }
        )
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconTint: Color
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable { /* Handle item click */ },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2D2D2D)
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF4CAF50) // Green subtitle
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = Color(0xFFBDBDBD),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ---------- Colors ----------
private val GreenStart = Color(0xFF1B8A5A)
private val GreenEnd = Color(0xFF0F6B45)
private val TextPrimary = Color(0xFF1C2B36)
private val TextSecondary = Color(0xFF6B7A86)
private val ScreenBg = Color(0xFFFFFFFF)

// ---------- Model ----------
private data class PremiumFeature(
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val title: String,
    val subtitle: String
)

private val features = listOf(
    PremiumFeature(
        Icons.Default.Close, Color(0xFFF57C00), Color(0xFFFFE8D1),
        "Ad-free Experience", "No more banner or interstitial ads"
    ),
    PremiumFeature(
        Icons.Default.Groups, Color(0xFFE53935), Color(0xFFFFE0E0),
        "Multiple Family Members", "Add up to 10 members"
    ),
    PremiumFeature(
        Icons.Default.Description, Color(0xFFF57C00), Color(0xFFFFE8D1),
        "Advanced Reports", "Download PDF & share"
    ),
    PremiumFeature(
        Icons.Default.CloudDone, Color(0xFFF57C00), Color(0xFFFFE8D1),
        "Cloud Backup & Sync", "Keep your data safe & synced"
    ),
    PremiumFeature(
        Icons.Default.SupportAgent, Color(0xFFF57C00), Color(0xFFFFE8D1),
        "Priority Support", "Get faster help from our team"
    )
)

// ---------- Screen ----------
@Composable
fun PremiumScreen(
    onBackClick: () -> Unit = {},
    onGetPremiumClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = ScreenBg,
        topBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = ScreenBg, shadowElevation = 0.dp) {
                Column(
                    Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    PremiumButton(onClick = onGetPremiumClick)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
//            Icon(
//                painter = painterResource(R.drawabl),
//                contentDescription = "Crown",
//                modifier = Modifier.size(80.dp),
//                tint = Color.Unspecified
//            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "MediCare Premium",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Unlock the complete health experience",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            features.forEach { feature ->
                FeatureRow(feature)
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

// ---------- Components ----------
@Composable
private fun FeatureRow(feature: PremiumFeature) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF8F9FA))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(feature.iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = feature.iconTint,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column {
            Text(
                text = feature.title,
                fontSize = 16.sp,
                color = TextPrimary,
                fontWeight = FontWeight.W900
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = feature.subtitle,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun PremiumButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(GreenStart, GreenEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Get Premium Now",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "₹299/year · 7-day free trial",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ---------- Previews ----------
@Preview(showBackground = true, showSystemUi = true, name = "My Profile")
@Composable
private fun MyProfilePreview() {
    MaterialTheme {
        MyProfile()
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Premium Screen")
@Composable
private fun PremiumScreenPreview() {
    MaterialTheme {
        PremiumScreen()
    }
}
