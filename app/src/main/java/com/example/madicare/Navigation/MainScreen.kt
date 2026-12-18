package com.example.madicare.Navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.madicare.Data.StartupPreferencesHelper
import com.example.madicare.Setting.settings.Onapplock.AppLockScreen
import com.example.madicare.Setting.settings.Onapplock.AppLockViewModel
import com.example.madicare.Setting.settings.Onapplock.PinKeypadOverlay
import com.example.madicare.Setting.settings.Profile.MyProfile
import com.example.madicare.Setting.settings.SettingsScreen
import com.example.madicare.UI.LoginScreen
import com.example.madicare.UI.MedicineDetails.MedicineDetailsScreen
import com.example.madicare.UI.Medicines.MyMedicinesScreen
import com.example.madicare.UI.Medicines.madicine_ADD.AddMedicineScreen
import com.example.madicare.UI.Onbordingscreen.OnboardingScreen
import com.example.madicare.UI.familymemeber.addmeber.family.FamilyCareRoute
import com.example.madicare.UI.familymemeber.addmeber.family.InviteFamilyMemberRoute
import com.example.madicare.ui.family.FamilyScreen
import com.example.madicare.ui.family.AddFamilyMemberScreen
import com.example.madicare.ui.family.CaregiverDetailScreen
import com.example.madicare.ui.family.FamilyViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.madicare.UI.home.MedicineAppScreen
import com.example.madicare.UI.permissions.PermissionScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.madicare.ui.health.HealthViewModel
import com.example.madicare.ui.health.HealthViewModelFactory
import com.example.madicare.ui.health.RoomHealthRepository
import com.example.madicare.ui.health.healthNavGraph
import com.example.madicare.DATABASE.AppDatabase
import com.example.madicare.UI.report.HealthReportScreen
import com.example.madicare.auth.presentation.AuthViewModel
import com.example.madicare.auth.presentation.GuestRestrictionDialog
import com.example.madicare.auth.presentation.EmailLinkSentScreen
import com.example.madicare.auth.presentation.SignupScreen
import com.example.madicare.auth.presentation.PhoneOtpScreen

@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val prefs = remember { StartupPreferencesHelper(context) }

    val authViewModel: AuthViewModel = hiltViewModel()
    val currentUser by authViewModel.currentUser.collectAsState()
    val isProfileChecked by authViewModel.isProfileChecked.collectAsState()
    val profileError by authViewModel.profileError.collectAsState()

    if (!isProfileChecked && currentUser != null && !currentUser!!.isAnonymous && !prefs.isProfileSetupDone && profileError == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF0E5A38))
        }
        return
    }

    if (profileError != null) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Connection Error",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFFDE3730)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = profileError ?: "Failed to fetch profile from cloud.",
                    textAlign = TextAlign.Center,
                    color = Color(0xFF757575)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { authViewModel.retryProfileCheck() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E5A38))
                ) {
                    Text("Retry")
                }
            }
        }
        return
    }

    val startDest = when {
        !prefs.isOnboardingDone -> Screen.Onboarding.route
        currentUser == null && !prefs.isLoggedIn && !prefs.isGuest -> Screen.Login.route
        !prefs.isProfileSetupDone -> Screen.ProfileSetup.route
        !prefs.isPermissionHandled -> Screen.Permission.route
        else -> Screen.Home.route
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Medicines.route,
        Screen.Reports.route,
        Screen.Health.route,
        Screen.Settings.route
    )

    val appLockViewModel: AppLockViewModel = hiltViewModel()
    val appLockState by appLockViewModel.uiState.collectAsState()
    val familyViewModel: FamilyViewModel = hiltViewModel()
    val familyUiState by familyViewModel.uiState.collectAsState()

    val healthContext = LocalContext.current
    val healthDb = remember { AppDatabase.getDatabase(healthContext) }
    val healthRepository = remember { RoomHealthRepository(healthDb.medicareDao()) }
    val healthViewModel: HealthViewModel = viewModel(
        factory = HealthViewModelFactory(healthRepository, MutableStateFlow("1"))
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.White,
            bottomBar = {
                if (showBottomBar) {
                    BottomNavigationBar(navController = navController)
                }
            }
        ) { paddingValues ->

            NavHost(
                navController = navController,
                startDestination = startDest,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onFinish = {
                            prefs.isOnboardingDone = true
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = {
                            prefs.isLoggedIn = true
                            val nextRoute = if (!prefs.isProfileSetupDone) Screen.ProfileSetup.route else Screen.Permission.route
                            navController.navigate(nextRoute) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onSkip = {
                            prefs.isGuest = true
                            val nextRoute = if (!prefs.isProfileSetupDone) Screen.ProfileSetup.route else Screen.Permission.route
                            navController.navigate(nextRoute) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToEmailLinkSent = { email ->
                            navController.navigate(Screen.EmailLinkSent.createRoute(email))
                        },
                        viewModel = authViewModel
                    )
                }
                composable(
                    route = Screen.EmailLinkSent.route,
                    arguments = listOf(
                        navArgument("email") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    EmailLinkSentScreen(
                        email = email,
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(Screen.SignUp.route) {
                    SignupScreen(
                        onNavigateToLogin = { navController.popBackStack() },
                        onNavigateToPhoneOtp = { verificationId ->
                            navController.navigate(Screen.PhoneOtp.createRoute(verificationId))
                        },
                        viewModel = authViewModel
                    )
                }
                composable(
                    route = Screen.PhoneOtp.route,
                    arguments = listOf(
                        navArgument("verificationId") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { backStackEntry ->
                    val verificationId = backStackEntry.arguments?.getString("verificationId") ?: ""
                    PhoneOtpScreen(
                        verificationId = verificationId,
                        onVerificationSuccess = {
                            navController.navigate(Screen.EmailLinkSent.createRoute(authViewModel.pendingSignupEmail))
                        },
                        onBackClick = { navController.popBackStack() },
                        viewModel = authViewModel
                    )
                }
                composable(Screen.ProfileSetup.route) {
                    com.example.madicare.UI.ONbording2.OnboardingFlow(
                        onSetupComplete = {
                            prefs.isProfileSetupDone = true
                            val nextRoute = if (!prefs.isPermissionHandled) Screen.Permission.route else Screen.Home.route
                            navController.navigate(nextRoute) {
                                popUpTo(Screen.ProfileSetup.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Permission.route) {
                    PermissionScreen(
                        onPermissionsHandled = {
                            prefs.isPermissionHandled = true
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Permission.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Home.route) {
                    MedicineAppScreen(
                        onScheduleClick = {
                            authViewModel.checkGuestAction("Add Medicine") {
                                navController.navigate(Screen.AddMedicine.createRoute())
                            }
                        },
                        onItemClick = { medicineId -> navController.navigate(Screen.MedicineDetails.createRoute(medicineId)) },
                        onSettingClick = { navController.navigate(Screen.Settings.route) },
                        onProfileClick = { navController.navigate(Screen.Profile.route) }
                    )
                }
                composable(Screen.Medicines.route) {
                    MyMedicinesScreen(
                        onAddClick = {
                            authViewModel.checkGuestAction("Add Medicine") {
                                navController.navigate(Screen.AddMedicine.createRoute())
                            }
                        },
                        onItemClick = { medicineId -> navController.navigate(Screen.MedicineDetails.createRoute(medicineId)) },
                        onBackClick = {
                            navController.navigate(Screen.Home.route)
                        }
                    )
                }
                composable(
                    route = Screen.AddMedicine.route,
                    arguments = listOf(navArgument("medicineId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    })
                ) {
                    AddMedicineScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Screen.MedicineDetails.route,
                    arguments = listOf(navArgument("medicineId") { type = NavType.StringType })
                ) {
                    MedicineDetailsScreen(
                        onBackClick = { navController.popBackStack() },
                        onEditClick = { medicineId -> navController.navigate(Screen.AddMedicine.createRoute(medicineId.toLongOrNull() ?: -1L)) },
                        onDeleted = { navController.popBackStack() }
                    )
                }
                composable(Screen.Reports.route) {
                    HealthReportScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(Screen.Family.route) {
                    FamilyScreen(
                        uiState = familyUiState,
                        onTabSelected = { familyViewModel.setSelectedTab(it) },
                        onAddFamilyMemberClick = { navController.navigate(Screen.AddFamilyMember.route) },
                        onMemberClick = { patientUid -> navController.navigate(Screen.CaregiverDetail.createRoute(patientUid)) },
                        onRevokeAccess = { caregiverUid -> familyViewModel.revokeAccess(caregiverUid) },
                        onRemoveMember = { patientUid -> familyViewModel.removeFamilyMember(patientUid) },
                        onEmailChanged = { familyViewModel.updateCaregiverEmail(it) },
                        onCodeDigitChanged = { index, digit -> familyViewModel.updateCodeDigit(index, digit) },
                        onConnectClick = { familyViewModel.verifyAndFindInvite() },
                        onAcceptInvite = { familyViewModel.acceptInvite() },
                        onDismissDialog = { familyViewModel.dismissConfirmDialog() }
                    )
                }


                //composable for health
                healthNavGraph(
                    navController = navController,
                    viewModel = healthViewModel
                )

                composable(Screen.AddFamilyMember.route) {
                    AddFamilyMemberScreen(
                        uiState = familyUiState,
                        onNicknameChanged = { familyViewModel.updateNickname(it) },
                        onGenerateCode = { familyViewModel.generateInviteCode() },
                        onShareCode = { familyViewModel.shareInviteCode() },
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Screen.CaregiverDetail.route,
                    arguments = listOf(navArgument("patientUid") { type = NavType.StringType })
                ) { backStackEntry ->
                    val patientUid = backStackEntry.arguments?.getString("patientUid") ?: ""

                    LaunchedEffect(patientUid) {
                        familyViewModel.selectPatient(patientUid)
                    }

                    CaregiverDetailScreen(
                        patientName = "Family Member",
                        doseEvents = familyUiState.selectedPatientDoseEvents,
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(Screen.AppLock.route) {
                    AppLockScreen(
                        viewModel = appLockViewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }
                composable(Screen.More.route) {
                    SettingsScreen(
                        onBackClick = { navController.popBackStack() },
                        onAccountClick = { navController.navigate(Screen.Profile.route) },
                        onNavigateToTestCenter = {
                            navController.navigate(Screen.ReminderTest.route)
                        },
                        onAppLockClick = {
                            navController.navigate(Screen.AppLock.route)
                        },
                        onNavigateToOnboarding = {
                            navController.navigate(Screen.Onboarding.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        onBackClick = { navController.popBackStack() },
                        onAccountClick = { navController.navigate(Screen.Profile.route) },
                        onNavigateToTestCenter = {
                            navController.navigate(Screen.ReminderTest.route)
                        },
                        onAppLockClick = {
                            navController.navigate(Screen.AppLock.route)
                        },
                        onNavigateToOnboarding = {
                            navController.navigate(Screen.Onboarding.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Profile.route) {
                    MyProfile(
                        onBackClick = { navController.popBackStack() },
                        onUpgradeAccountClick = {
                            navController.navigate(Screen.Login.route)
                        },
                        onLogout = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        // Guest restriction dialog overlay
        if (authViewModel.showGuestDialog) {
            GuestRestrictionDialog(
                featureName = authViewModel.restrictedFeatureName,
                onDismiss = { authViewModel.dismissGuestDialog() },
                onUpgrade = {
                    authViewModel.dismissGuestDialog()
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        // Global App Lock Overlay if locked and app lock is enabled
        if (appLockState.isEnabled && !appLockState.isUnlocked) {
            PinKeypadOverlay(
                title = "Unlock MediCare",
                subtitle = appLockState.errorMessage ?: "Enter your 4-digit PIN",
                enteredPinLength = appLockState.enteredPin.length,
                showBiometric = appLockState.isBiometricEnabled,
                onDigitClick = { appLockViewModel.onPinDigitEntered(it) },
                onDeleteClick = { appLockViewModel.onPinDelete() },
                onCancel = {},
                onBiometricClick = { appLockViewModel.unlockWithBiometric() }
            )
        }
    }
}
