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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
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
    object More : Screen("more", "More", Icons.Outlined.MoreHoriz)
    object AddMedicine : Screen("add_medicine?medicineId={medicineId}", "Add Medicine", Icons.Filled.Home) {
        fun createRoute(medicineId: Long = -1L) = "add_medicine?medicineId=$medicineId"
    }
    object MedicineDetails : Screen("medicine_details/{medicineId}", "Medicine Details", Icons.Filled.Home) {
        fun createRoute(medicineId: String) = "medicine_details/$medicineId"
    }
    object ReminderTest : Screen("reminder_test", "Test Center", Icons.Outlined.Assignment)
    object Settings : Screen("settings", "Settings", Icons.Outlined.Settings)
}

// List of all tabs (unchanged)
val bottomNavItems = listOf(
    Screen.Home,
    Screen.Medicines,
    Screen.Reports,
    Screen.Family,
    Screen.More
)

// Same look as Home / My Medicines / Reports
private val NavDeep = Color(0xFF12383C)
private val NavSoft = NavDeep.copy(alpha = 0.58f)
private val NavLine = Color(0xFFC3DCDF)

private val BarShape = RoundedCornerShape(50)

/**
 * Floating bottom bar.
 *
 * Alignment: every tab is an equal-width column with the SAME fixed-size icon slot
 * (56 x 32) and a single-line label, so icons and text sit on the same baselines
 * no matter which tab is selected or how long its title is.
 *
 * Bar height is 72dp plus 10dp of padding above and below (92dp total, before the
 * system navigation inset).
 */
@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal =5.dp, vertical = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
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
            .padding(top = 5.dp, bottom = 5.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = source, indication = null, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,

    ) {
        // Fixed-size slot: icons line up even when the indicator is hidden
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(50))
                .background(indicator),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = screen.icon,
                contentDescription = screen.title,
                tint = iconTint,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.height(4.dp))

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
            composable(Screen.More.route) { Text("More Screen") }
        }
    }
}