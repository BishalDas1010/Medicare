package com.example.madicare.Navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.madicare.UI.ONbording2.PrimaryGreen
import com.example.madicare.ui.theme.BorderColor

// 1. Navigation routes (unchanged)
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Medicines : Screen("medicines", "Medicines", Icons.Outlined.DateRange)
    object Reports : Screen("reports", "Reports", Icons.Outlined.Assignment)
    object Family : Screen("family", "Family", Icons.Outlined.People)

   //this screen for health
    object Health: Screen(route = com.example.madicare.ui.health.HealthRoutes.DASHBOARD, "Health", Icons.Outlined.Thermostat)
    object More : Screen("more", "More", Icons.Outlined.MoreHoriz) // no longer shown in the bar
    object AddMedicine : Screen("add_medicine?medicineId={medicineId}", "Add Medicine", Icons.Filled.Home) {
        fun createRoute(medicineId: Long = -1L) = "add_medicine?medicineId=$medicineId"
    }
    object MedicineDetails : Screen("medicine_details/{medicineId}", "Medicine Details", Icons.Filled.Home) {
        fun createRoute(medicineId: String) = "medicine_details/$medicineId"
    }
    object ReminderTest : Screen("reminder_test", "Test Center", Icons.Outlined.Assignment)
    object Settings : Screen("settings", "Settings", Icons.Outlined.Settings)
    object AppLock : Screen("app_lock", "App Lock", Icons.Default.Lock)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object InviteFamilyMember : Screen("invite_family_member", "Invite Family Member", Icons.Filled.Home)
    object AddFamilyMember : Screen("add_family_member", "Add Family Member", Icons.Filled.Home)
    object CaregiverDetail : Screen("caregiver_detail/{patientUid}", "Caregiver Detail", Icons.Filled.Home) {
        fun createRoute(patientUid: String) = "caregiver_detail/$patientUid"
    }
    object Onboarding : Screen("onboarding", "Onboarding", Icons.Filled.Home)
    object ProfileSetup : Screen("profile_setup", "Profile Setup", Icons.Default.Person)
    object Login : Screen("login", "Login", Icons.Filled.Home)
    object Permission : Screen("permission", "Permission", Icons.Filled.Home)
    object SignIn : Screen("signin", "Sign In", Icons.Filled.Home)
    object SignUp : Screen("signup", "Sign Up", Icons.Filled.Home)
    object ForgotPassword : Screen("forgot_password", "Forgot Password", Icons.Filled.Home)
    object EmailLinkSent : Screen("email_link_sent?email={email}", "Check Email", Icons.Filled.Home) {
        fun createRoute(email: String = "") = "email_link_sent?email=$email"
    }
    object PhoneOtp : Screen("phone_otp/{verificationId}", "Phone OTP", Icons.Filled.Home) {
        fun createRoute(verificationId: String) = "phone_otp/$verificationId"
    }
}

// Tabs shown in the bar: Home, Medicines, Reports, Family, Settings
val bottomNavItems = listOf(
    Screen.Home,
    Screen.Medicines,
    Screen.Reports,
    Screen.Health,
    Screen.Settings
)

// Same colours as before

private val NavDeep = PrimaryGreen
private val NavSoft = PrimaryGreen.copy(alpha = 0.58f)
private val NavLine = BorderColor

// Medicine App Bottom Navigation


private val BarShape = RoundedCornerShape(50)

/**
 * Floating bottom bar:  [Home] [Medicines] [Reports] [Family] [Settings]
 *
 * - Selected tab = filled circle with a white icon, bold label below.
 * - Other tabs   = plain icon with label below.
 */
@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
                .shadow(
                    14.dp, BarShape,
                    ambientColor = NavDeep.copy(alpha = 0.12f),
                    spotColor = NavDeep.copy(alpha = 0.25f)
                )
                .clip(BarShape)
                .background(Color.White)
                .border(1.dp, NavLine, BarShape)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { screen ->
                val isSelected = currentRoute == screen.route
                NavItem(
                    screen = screen,
                    selected = isSelected,
                    modifier = Modifier.weight(1f)
                ) {
                    if (!isSelected) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    }
}

//@Composable
//private fun CenterAddButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
//    val source = remember { MutableInteractionSource() }
//    val pressed by source.collectIsPressedAsState()
//    val scale by animateFloatAsState(
//        targetValue = if (pressed) 0.9f else 1f,
//        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
//        label = "addPress"
//    )
//
//}

@Composable
private fun NavItem(
    screen: Screen,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "navPress"
    )
    val indicator by animateColorAsState(if (selected) NavDeep else Color.Transparent, tween(250), label = "navBg")
    val iconTint by animateColorAsState(if (selected) Color.White else NavSoft, tween(250), label = "navIcon")
    val labelColor by animateColorAsState(if (selected) NavDeep else NavSoft, tween(250), label = "navLabel")

    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 4.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = source, indication = null, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Fixed-size circle slot: icons line up even when the circle is hidden
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(indicator),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = screen.icon,
                contentDescription = screen.title,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(Modifier.height(2.dp))

        Text(
            text = screen.title,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = labelColor
        )
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PreviewBottomNavigationBar() {
    val mockNavController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = mockNavController) }
    ) { paddingValues ->
        NavHost(
            navController = mockNavController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) { Text("Home Screen") }
            composable(Screen.Medicines.route) { Text("Medicines Screen") }
            composable(Screen.Reports.route) { Text("Reports Screen") }
            composable(Screen.Family.route) { Text("Family Screen") }
            composable(Screen.Settings.route) { Text("Settings Screen") }
            composable(Screen.AddMedicine.route) { Text("Add Medicine Screen") }
        }
    }
}