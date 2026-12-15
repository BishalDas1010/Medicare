package com.example.madicare.UI.familymemeber.addmeber
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// --- Colors ---
val PrimaryGreen = Color(0xFF119D6F)
val LightGreenBg = Color(0xFFE6F6F0)
val WaitingOrange = Color(0xFFF4A261)
val LightOrangeBg = Color(0xFFFDF3E7)
val BackgroundGray = Color(0xFFF7F8FA)
val TextDark = Color(0xFF1E1E1E)
val TextGray = Color(0xFF8A8D93)
val TrackGray = Color(0xFFE5E7EB)
val LowStockRed = Color(0xFFE57373)



@Composable
fun MedicineTrackerScreen(
    viewModel: MedicineViewModel = viewModel() // Injecting ViewModel
) {
    // Collecting State from ViewModel
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        TopHeader(userName = uiState.userName, date = uiState.date)
        Spacer(modifier = Modifier.height(24.dp))

        CustomTabs(
            selectedTab = uiState.selectedTab,
            onTabSelected = viewModel::onTabSelected
        )
        Spacer(modifier = Modifier.height(24.dp))

        MedicineStatusSection(statuses = uiState.statuses)
        Spacer(modifier = Modifier.height(32.dp))

        MedicineStockSection(stocks = uiState.stocks)
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun TopHeader(userName: String, date: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = CircleShape,
            color = BackgroundGray,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.padding(10.dp),
                tint = TextDark
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Surface(
            shape = CircleShape,
            color = Color.LightGray,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                modifier = Modifier.padding(8.dp),
                tint = Color.Gray
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = userName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = date,
                fontSize = 14.sp,
                color = TextGray
            )
        }
    }
}



@Composable
fun CustomTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf("Today", "Week", "Month")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(
                BackgroundGray,
                RoundedCornerShape(24.dp)
            )
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, title ->

            val isSelected = selectedTab == index

            val animatedColor by animateColorAsState(
                targetValue = if (isSelected)
                    PrimaryGreen else Color.Transparent,
                label = "TabColor"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(animatedColor)
                    .clickable {
                        onTabSelected(index)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = if (isSelected)
                        Color.White else TextGray,
                    fontWeight = if (isSelected)
                        FontWeight.SemiBold
                    else
                        FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}


@Composable
fun MedicineStatusSection(statuses: List<MedicineStatus>) {
    Text(
        text = "Today's Medicine Status",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark
    )
    Spacer(modifier = Modifier.height(16.dp))

    statuses.forEachIndexed { index, status ->
        MedicineStatusItem(
            status = status,
            isLast = index == statuses.lastIndex
        )
    }
}

@Composable
fun MedicineStatusItem(status: MedicineStatus, isLast: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (status.isTaken) {
                Surface(
                    shape = CircleShape,
                    color = PrimaryGreen,
                    modifier = Modifier.size(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(2.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .border(2.dp, PrimaryGreen, CircleShape)
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(40.dp)
                        .background(TrackGray)
                        .align(Alignment.BottomCenter)
                        .offset(y = 20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = status.time,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            modifier = Modifier.width(70.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = status.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            if (status.subtitle.isNotEmpty()) {
                Text(
                    text = status.subtitle,
                    fontSize = 12.sp,
                    color = TextGray
                )
            }
        }

        StatusBadge(status = status)
    }
}

@Composable
fun StatusBadge(status: MedicineStatus) {
    val bgColor = if (status.isTaken) LightGreenBg else LightOrangeBg
    val contentColor = if (status.isTaken) PrimaryGreen else WaitingOrange
    val text = if (status.isTaken) "Taken\n${status.takenTime}" else "Waiting"

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Replaced Canvas with standard Image Icon
            Icon(
                imageVector = if (status.isTaken) Icons.Default.Check else Icons.Outlined.Schedule,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = contentColor,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun MedicineStockSection(stocks: List<MedicineStock>) {
    Text(
        text = "Medicine Stock",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark
    )
    Spacer(modifier = Modifier.height(16.dp))

    stocks.forEach { stock ->
        StockCard(stock = stock)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun StockCard(stock: MedicineStock) {
    val progressColor = if (stock.currentStock.toFloat() / stock.totalStock < 0.3f) LowStockRed else PrimaryGreen
    val percentage = "${((stock.currentStock.toFloat() / stock.totalStock) * 100).toInt()}%"

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BackgroundGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Replaced Canvas Bottle with actual Image Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFF0F4F8), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFD0D7E0), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = "Medicine Bottle",
                    tint = stock.bottleCapColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stock.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stock.currentStock} / ${stock.totalStock}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { stock.currentStock.toFloat() / stock.totalStock.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = progressColor,
                    trackColor = TrackGray,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = percentage,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextGray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMedicineTracker() {
    MaterialTheme {
        // Providing a dummy ViewModel or direct state for preview
        val dummyState = MedicineUiState(
            statuses = listOf(
                MedicineStatus("1", "8:00 AM", "Paracetamol", "Daily", true, "8:05 AM"),
                MedicineStatus("2", "2:00 PM", "Vitamin D3", "", false),
                MedicineStatus("3", "8:00 PM", "BP Medicine", "", false)
            ),
            stocks = listOf(
                MedicineStock("1", "Paracetamol", 20, 30, Color(0xFF4DB6AC)),
                MedicineStock("2", "Vitamin D3", 15, 30, Color(0xFFFFB74D)),
                MedicineStock("3", "BP Medicine", 8, 30, Color(0xFFE57373))
            )
        )
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing
        ) {innerpadding->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerpadding)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                TopHeader(dummyState.userName, dummyState.date)
                Spacer(modifier = Modifier.height(24.dp))
                CustomTabs(dummyState.selectedTab, {})
                Spacer(modifier = Modifier.height(24.dp))
                MedicineStatusSection(dummyState.statuses)
                Spacer(modifier = Modifier.height(32.dp))
                MedicineStockSection(dummyState.stocks)
            }
        }
    }
}