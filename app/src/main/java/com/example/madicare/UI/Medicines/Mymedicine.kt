package com.example.madicare.UI.Medicines

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.example.madicare.R
import com.example.madicare.util.safePainterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

// ==========================================
// LOOK (same soft mist / deep teal / amber as the home screen)
// ==========================================
private val HmMist = Color(0xFFF3F7F6)
private val HmTint = Color(0xFFDDEBEC)
private val HmTintDeep = Color(0xFFC3DCDF)
private val HmDeep = Color(0xFF12383C)
private val HmTeal = Color(0xFF2F8F94)
private val HmAmber = Color(0xFFF0A24B)
private val HmAmberText = Color(0xFF8A4F08)
private val HmSoft = HmDeep.copy(alpha = 0.58f)

/** Springy press feedback: shrinks slightly while held, then pops back. */
private fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "press"
    )
    this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

/** Two capsules that bob and tilt gently, drawn with Canvas. */
@Composable
private fun FloatingPills(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "float")
    val bob by transition.animateFloat(
        initialValue = -7f, targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val tilt by transition.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    Canvas(modifier) {
        fun capsule(center: Offset, w: Float, h: Float, deg: Float, left: Color, right: Color) {
            rotate(deg, pivot = center) {
                val topLeft = Offset(center.x - w / 2f, center.y - h / 2f)
                val radius = CornerRadius(h / 2f)
                drawRoundRect(left, topLeft, Size(w, h), radius)
                clipRect(left = center.x) { drawRoundRect(right, topLeft, Size(w, h), radius) }
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(topLeft.x + h * 0.25f, topLeft.y + h * 0.16f),
                    size = Size(w * 0.46f, h * 0.13f),
                    cornerRadius = CornerRadius(h * 0.065f)
                )
            }
        }
        capsule(
            Offset(size.width * 0.58f, size.height * 0.32f + bob),
            size.width * 0.62f, size.width * 0.27f, -28f + tilt,
            Color(0xFFF6F2EA), HmAmber
        )
        capsule(
            Offset(size.width * 0.42f, size.height * 0.74f - bob),
            size.width * 0.5f, size.width * 0.22f, 24f - tilt,
            Color.White, Color(0xFF6FB3B8)
        )
    }
}

// ==========================================
// STATEFUL SCREEN (unchanged)
// ==========================================
@Composable
fun MyMedicinesScreen(
    viewModel: MedicinesViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    MyMedicinesContent(
        uiState = uiState,
        onFilterSelected = viewModel::onFilterSelected,
        onBackClick = onBackClick,
        onAddClick = onAddClick,
        onItemClick = onItemClick
    )
}

// ==========================================
// STATELESS CONTENT
// ==========================================
@Composable
fun MyMedicinesContent(
    uiState: MedicinesUiState,
    onFilterSelected: (FilterType) -> Unit,
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (String) -> Unit = {}
) {
    Box(Modifier.fillMaxSize().background(HmMist)) {
        Column(Modifier.fillMaxSize()) {

            // Header: round back button + count chip
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(46.dp)
                        .bounceClick(onBackClick)
                        .shadow(
                            6.dp, CircleShape,
                            ambientColor = HmDeep.copy(alpha = 0.12f), spotColor = HmDeep.copy(alpha = 0.2f)
                        )
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = HmDeep, modifier = Modifier.size(22.dp))
                }


            }

            // Title
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                Text(
                    "My medicines",
                    fontSize = 34.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold,
                    color = HmDeep
                )


                    val n = uiState.medicines.size
                    Text(
                        text = if (n == 1) "1 medicine" else "$n medicines",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HmDeep,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(HmTint)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text("Everything in your cabinet, and how much is left.", fontSize = 14.sp, color = HmSoft)
            }

            // Filter pills
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterType.entries.forEach { filter ->
                    FilterChip(
                        text = filter.label,
                        isSelected = uiState.selectedFilter == filter,
                        onClick = { onFilterSelected(filter) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (uiState.medicines.isEmpty()) {
                EmptyMedicinesState(Modifier.fillMaxSize())
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 130.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.medicines, key = { _, m -> m.id }) { index, medicine ->
                        Staggered(index) {
                            MedicineCard(medicine = medicine, index = index, onClick = { onItemClick(medicine.id) })
                        }
                    }
                }
            }
        }

        // Soft fade so rows don't collide with the button
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(120.dp)
                .background(Brush.verticalGradient(listOf(HmMist.copy(alpha = 0f), HmMist)))
        )

        AddBar(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 20.dp)
        )
    }
}

/** Fades and slides content in, delayed by [index] (capped) so rows arrive one after another. */
@Composable
private fun Staggered(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val delay = index.coerceAtMost(6) * 70
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(400, delayMillis = delay)) +
                slideInVertically(tween(400, delayMillis = delay)) { it / 4 }
    ) { content() }
}

// ==========================================
// FILTER PILL
// ==========================================
@Composable
fun FilterChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (isSelected) HmDeep else Color.White, tween(250), label = "chipBg")
    val fg by animateColorAsState(if (isSelected) Color.White else HmDeep, tween(250), label = "chipFg")
    val shape = RoundedCornerShape(50)

    Text(
        text = text,
        color = fg,
        fontSize = 13.sp,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
        modifier = Modifier
            .bounceClick(onClick)
            .clip(shape)
            .background(bg)
            .then(if (isSelected) Modifier else Modifier.border(1.dp, HmTintDeep, shape))
            .padding(horizontal = 18.dp, vertical = 10.dp)
    )
}

// ==========================================
// MEDICINE CARD: soft white card, stock bar that fills in
// ==========================================
@Composable
fun MedicineCard(medicine: MedicineItem, index: Int = 0, onClick: () -> Unit = {}) {
    val low = medicine.progress <= 0.2f
    val mid = medicine.progress <= 0.5f
    val stockColor = if (mid) HmAmber else HmTeal
    val shape = RoundedCornerShape(28.dp)

    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val fill by animateFloatAsState(
        targetValue = if (shown) medicine.progress.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(800, delayMillis = 200 + index.coerceAtMost(6) * 70, easing = FastOutSlowInEasing),
        label = "stock"
    )

    Column(
        Modifier
            .fillMaxWidth()
            .bounceClick(onClick)
            .shadow(
                10.dp, shape,
                ambientColor = HmDeep.copy(alpha = 0.08f), spotColor = HmDeep.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(Color.White)
            .then(if (low) Modifier.border(2.dp, HmAmber, shape) else Modifier)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color(medicine.pillColorHex).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = safePainterResource(id = medicine.bottleDrawable, fallbackId = R.drawable.bluebotttle),
                    contentDescription = "Bottle icon",
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(medicine.name, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep)
                Text(medicine.description, fontSize = 13.sp, color = HmSoft)
            }

            Spacer(Modifier.width(8.dp))

            Text(
                medicine.percentage,
                fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
                color = if (mid) HmAmberText else HmTeal,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (mid) HmAmber.copy(alpha = 0.22f) else HmTeal.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${medicine.remaining}",
                fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = HmDeep
            )
            Text(" of ${medicine.total} left", fontSize = 13.sp, color = HmSoft)
            Spacer(Modifier.weight(1f))
            if (low) {
                Text(
                    "Running low", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HmAmberText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(HmAmber.copy(alpha = 0.25f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(50))
                .background(HmTint)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fill)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(stockColor)
            )
        }
    }
}

// ==========================================
// EMPTY STATE
// ==========================================
@Composable
fun EmptyMedicinesState(modifier: Modifier = Modifier) {
    Box(modifier.padding(horizontal = 20.dp, vertical = 8.dp), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 12.dp))
                .background(HmTint)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FloatingPills(Modifier.size(width = 150.dp, height = 130.dp))
            Spacer(Modifier.height(10.dp))
            Text(
                "No medicines yet", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                color = HmDeep, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Tap Add below to put your first one in the cabinet.",
                fontSize = 14.sp, color = HmSoft, textAlign = TextAlign.Center
            )
        }
    }
}

// ==========================================
// ADD BUTTON (bottom-right, same as home)
// ==========================================
@Composable
private fun AddBar(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .bounceClick(onClick)
            .shadow(
                18.dp, RoundedCornerShape(50),
                ambientColor = HmDeep.copy(alpha = 0.2f), spotColor = HmDeep.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(50))
            .background(HmDeep)
            .padding(start = 6.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(HmAmber),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, "Add medicine", tint = HmDeep, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text("Add", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

// ==========================================
// PREVIEW
// ==========================================
@Preview(showBackground = true, device = "id:pixel_5")
@Composable
fun PreviewMyMedicinesScreen() {
    val dummyState = MedicinesUiState(
        medicines = listOf(
            MedicineItem("1", "Paracetamol", "500 mg - 1 tablet daily", 20, 30, com.example.madicare.R.drawable.bluebotttle),
            MedicineItem("2", "Vitamin D3", "1000 IU - 1 tablet daily", 15, 30, com.example.madicare.R.drawable.bottle_orange),
            MedicineItem("3", "BP Medicine", "Amlodipine 5 mg - 1 tablet", 4, 30, com.example.madicare.R.drawable.buttlered)
        )
    )
    MaterialTheme {
        MyMedicinesContent(
            uiState = dummyState,
            onFilterSelected = {},
            onBackClick = {},
            onAddClick = {}
        )
    }
}