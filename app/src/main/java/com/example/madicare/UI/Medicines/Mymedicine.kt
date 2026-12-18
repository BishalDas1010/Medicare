package com.example.madicare.UI.Medicines

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.madicare.R
import com.example.madicare.ui.theme.*
import com.example.madicare.util.safePainterResource

private val Bg = Color(0xFFF5F8F5)
private val Green = Color(0xFF1F6B53)
private val Mint = Color(0xFFE6F0EA)
private val Ink = Color(0xFF1B332B)
private val Soft = Color(0xFF5F746B)
private val Amber = Color(0xFFE8933A)
private val AmberText = Color(0xFF8A4B0B)

@Composable
fun MyMedicinesScreen(
    viewModel: MedicinesViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    MyMedicinesContent(uiState, viewModel::onFilterSelected, onBackClick, onAddClick, onItemClick)
}

@Composable
fun MyMedicinesContent(
    uiState: MedicinesUiState,
    onFilterSelected: (FilterType) -> Unit,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (String) -> Unit = {}
) {
    Box(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxSize()) {
            val count = uiState.medicines.size
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)) {
                Text("My medicines", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(
                    "$count ${if (count == 1) "medicine" else "medicines"} shown",
                    fontSize = 14.sp, color = Soft
                )
            }

            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterType.entries.forEach { filter ->
                    FilterChip(filter.label, uiState.selectedFilter == filter) { onFilterSelected(filter) }
                }
            }
            Spacer(Modifier.height(12.dp))

            if (uiState.medicines.isEmpty()) {
                // Assumes the first filter is "All"
                EmptyMedicinesState(filtered = uiState.selectedFilter != FilterType.entries.first())
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { SummaryCard(uiState.medicines) }
                    items(uiState.medicines, key = { it.id }) { medicine ->
                        MedicineCard(medicine) { onItemClick(medicine.id) }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddClick,
            icon = { Icon(Icons.Filled.Add, null) },
            text = { Text("Add medicine") },
            containerColor = Green,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(20.dp)
        )
    }
}

@Composable
fun FilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) Green else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        Alignment.Center
    ) {
        Text(
            text, fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else Soft
        )
    }
}

@Composable
fun MedicineCard(medicine: MedicineItem, index: Int = 0, onClick: () -> Unit = {}) {
    val low = medicine.progress <= 0.2f
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(Mint), Alignment.Center) {
                Image(
                    safePainterResource(id = medicine.bottleDrawable, fallbackId = R.drawable.bluebotttle),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    medicine.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(medicine.description, fontSize = 14.sp, color = Soft)
            }
        }
        LinearProgressIndicator(
            progress = { medicine.progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = if (low) Amber else Green,
            trackColor = Mint
        )
        Row {
            Text("${medicine.remaining} of ${medicine.total} left", Modifier.weight(1f), fontSize = 14.sp, color = Ink)
            if (low) Text("Refill soon", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AmberText)
        }
    }
}

@Composable
fun EmptyMedicinesState(modifier: Modifier = Modifier, filtered: Boolean = false) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(painterResource(R.drawable.bluebotttle), null, Modifier.size(96.dp))
        Text(
            if (filtered) "Nothing in this filter" else "No medicines yet",
            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink
        )
        Text(
            if (filtered) "Choose another filter to see your medicines."
            else "Tap Add medicine to add your first one.",
            fontSize = 14.sp, color = Soft, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SummaryCard(medicines: List<MedicineItem>) {
    val low = medicines.filter { it.progress <= 0.2f }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Green)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Your cabinet", fontSize = 18.sp, color = Color.White)

        Row {
            listOf(
                "${medicines.size}" to "Medicines",
                "${medicines.sumOf { it.remaining }}" to "Doses left",
                "${low.size}" to "To refill"
            ).forEach { (value, label) ->
                Column(Modifier.weight(1f)) {
                    Text(value, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }

        Text(
            if (low.isEmpty()) "You're well stocked."
            else "Refill soon: ${low.joinToString { it.name }}",
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .padding(14.dp),
            fontSize = 14.sp,
            color = Color.White
        )
    }
}

@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun PreviewMyMedicinesScreen() {
    val state = MedicinesUiState(
        medicines = listOf(
            MedicineItem("1", "Paracetamol", "500 mg - 1 tablet daily", 20, 30, R.drawable.bluebotttle),
            MedicineItem("2", "BP Medicine", "Amlodipine 5 mg - 1 tablet", 4, 30, R.drawable.buttlered)
        )
    )
    MaterialTheme { MyMedicinesContent(state, {}, {}, {}) }
}