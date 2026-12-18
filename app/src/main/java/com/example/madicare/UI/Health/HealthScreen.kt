package com.example.madicare.ui.health

import android.text.format.DateUtils
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/* =============================================================================
 * NAVIGATION
 *
 * Inside your existing NavHost { ... }:
 *     healthNavGraph(navController, healthViewModel)
 * and point your bottom-bar "Health" tab at HealthRoutes.DASHBOARD.
 * ========================================================================== */

object HealthRoutes {
    const val DASHBOARD = "health_dashboard"
    const val DETAIL = "health_detail/{category}"
    fun detail(category: HealthCategory) = "health_detail/${category.key}"
}

fun NavGraphBuilder.healthNavGraph(
    navController: NavHostController,
    viewModel: HealthViewModel,
    /** Optional: put your existing Period / Symptoms cards here, so nothing gets duplicated. */
    topContent: @Composable () -> Unit = {}
) {
    composable(HealthRoutes.DASHBOARD) {
        HealthDashboardScreen(
            viewModel = viewModel,
            onOpenCategory = { navController.navigate(HealthRoutes.detail(it)) },
            topContent = topContent
        )
    }
    composable(
        route = HealthRoutes.DETAIL,
        arguments = listOf(navArgument("category") { type = NavType.StringType })
    ) { entry ->
        val category = HealthCategory.fromKey(entry.arguments?.getString("category"))
            ?: return@composable
        HealthDetailScreen(
            category = category,
            viewModel = viewModel,
            onBack = { navController.popBackStack() }
        )
    }
}

/* =============================================================================
 * THEME TOKENS
 * ========================================================================== */

private val OffWhite = Color(0xFFF7F8FA)
private val CardWhite = Color.White
private val TextPrimary = Color(0xFF1C1F24)
private val TextSecondary = Color(0xFF7A808A)
private val GridColor = Color(0xFFE9ECF0)
private val ShapeCard = RoundedCornerShape(20.dp)

private data class CategoryStyle(val icon: ImageVector, val pastel: Color, val accent: Color)

private fun HealthCategory.style(): CategoryStyle = when (this) {
    HealthCategory.WATER -> CategoryStyle(Icons.Filled.WaterDrop, Color(0xFFE3F2FD), Color(0xFF3D9BE9))
    HealthCategory.HEART_RATE -> CategoryStyle(Icons.Filled.Favorite, Color(0xFFFCE4EC), Color(0xFFE85D80))
    HealthCategory.BLOOD_PRESSURE -> CategoryStyle(Icons.Filled.Speed, Color(0xFFFFEBDD), Color(0xFFE8743B))
    HealthCategory.SLEEP -> CategoryStyle(Icons.Filled.Bedtime, Color(0xFFEDE9FB), Color(0xFF7E6BE0))
    HealthCategory.WEIGHT -> CategoryStyle(Icons.Filled.MonitorWeight, Color(0xFFE6F4EA), Color(0xFF43A25E))
    HealthCategory.GLUCOSE -> CategoryStyle(Icons.Filled.Bloodtype, Color(0xFFFDE7E7), Color(0xFFD64545))
    HealthCategory.TEMPERATURE -> CategoryStyle(Icons.Filled.Thermostat, Color(0xFFFFF4D6), Color(0xFFE6A100))
    HealthCategory.SPO2 -> CategoryStyle(Icons.Filled.Air, Color(0xFFE0F5F2), Color(0xFF1AA392))
}

private const val DISCLAIMER =
    "Readings are for tracking only and are not a diagnosis. Talk to a doctor about any health concerns."

/* =============================================================================
 * DASHBOARD
 * ========================================================================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthDashboardScreen(
    viewModel: HealthViewModel,
    onOpenCategory: (HealthCategory) -> Unit,
    modifier: Modifier = Modifier,
    topContent: @Composable () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    var showLogSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = OffWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showLogSheet = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Log") },
                containerColor = Color(0xFF3855F9),
                contentColor = Color.White
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Health", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            if (state.isLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            item { topContent() }
            if (state.memberId == null) {
                item { Text("Select a family member to see their health records.", color = TextSecondary) }
            }
            state.error?.let { err ->
                item { Text(err, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
            items(HealthCategory.values().toList(), key = { it.key }) { category ->
                val latest = remember(state.records, category) {
                    state.records.firstOrNull { it.category == category.key }
                }
                val spark = remember(state.records, category, state.tempUnit) {
                    sparkline(state.records, category, state.tempUnit)
                }
                HealthCategoryCard(
                    category = category,
                    latest = latest,
                    spark = spark,
                    tempUnit = state.tempUnit,
                    onClick = { onOpenCategory(category) }
                )
            }
            item { Text(DISCLAIMER, color = TextSecondary, fontSize = 12.sp) }
        }
    }

    if (showLogSheet) {
        ModalBottomSheet(onDismissRequest = { showLogSheet = false }, containerColor = CardWhite) {
            Column(Modifier.padding(bottom = 24.dp)) {
                Text(
                    "Log a reading",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                HealthCategory.values().forEach { category ->
                    val style = category.style()
                    ListItem(
                        headlineContent = { Text(category.title) },
                        leadingContent = {
                            Box(
                                Modifier.size(40.dp).background(style.pastel, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) { Icon(style.icon, null, tint = style.accent, modifier = Modifier.size(22.dp)) }
                        },
                        modifier = Modifier.clickable {
                            showLogSheet = false
                            viewModel.startAdd(category)
                            onOpenCategory(category)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HealthCategoryCard(
    category: HealthCategory,
    latest: HealthRecord?,
    spark: List<Double>,
    tempUnit: TempUnit,
    onClick: () -> Unit
) {
    val style = category.style()
    Card(
        onClick = onClick,
        shape = ShapeCard,
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(category.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                if (latest == null) {
                    Text("No data", color = TextSecondary, fontSize = 14.sp)
                } else {
                    Text(latest.displayText(tempUnit), color = style.accent, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    Text(formatDateTime(latest.timestamp), color = TextSecondary, fontSize = 12.sp)
                }
            }
            if (spark.size >= 2) {
                Sparkline(spark, style.accent, Modifier.width(64.dp).height(32.dp))
                Spacer(Modifier.width(12.dp))
            }
            Box(
                Modifier.size(52.dp).background(style.pastel, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(style.icon, contentDescription = null, tint = style.accent) }
        }
    }
}

@Composable
private fun Sparkline(values: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val min = values.min()
        val span = (values.max() - min).takeIf { it > 0 } ?: 1.0
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = stepX * i
            val y = size.height - ((v - min) / span).toFloat() * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/* =============================================================================
 * DETAIL SCREEN
 * ========================================================================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthDetailScreen(
    category: HealthCategory,
    viewModel: HealthViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val form by viewModel.form.collectAsState()
    val style = category.style()
    val snackbar = remember { SnackbarHostState() }
    var pendingDelete by remember { mutableStateOf<HealthRecord?>(null) }

    LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(it) } }
    DisposableEffect(Unit) { onDispose { viewModel.dismissForm() } }

    val records = remember(state.records, category) { state.records.filter { it.category == category.key } }
    val ranges = category.availableRanges
    val range = if (state.range in ranges) state.range else ranges.first()
    val chart = remember(records, range, state.tempUnit) {
        buildChartData(records, category, range, state.tempUnit)
    }

    Scaffold(
        containerColor = OffWhite,
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(category.title, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OffWhite),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.startAdd(category) },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Add Record") },
                containerColor = style.accent,
                contentColor = Color.White
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { LatestCard(category, records.firstOrNull(), state.tempUnit) }

            if (records.isEmpty()) {
                item { EmptyState(category) { viewModel.startAdd(category) } }
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ranges.forEach { r ->
                            FilterChip(
                                selected = r == range,
                                onClick = { viewModel.setRange(r) },
                                label = { Text(r.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = style.pastel,
                                    selectedLabelColor = style.accent
                                )
                            )
                        }
                        if (category == HealthCategory.TEMPERATURE) {
                            Spacer(Modifier.weight(1f))
                            TempUnit.values().forEach { u ->
                                FilterChip(
                                    selected = state.tempUnit == u,
                                    onClick = { viewModel.onFormTempUnitChange(u) },
                                    label = { Text(u.symbol) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = style.pastel,
                                        selectedLabelColor = style.accent
                                    )
                                )
                            }
                        }
                    }
                }
                item {
                    Card(
                        shape = ShapeCard,
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            HealthChart(chart, style.accent)
                            if (chart.twoSeries) {
                                Text("Darker line: systolic · Lighter line: diastolic", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                item { Text("History", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = TextPrimary) }
                items(records, key = { it.id }) { record ->
                    HistoryRow(
                        record = record,
                        tempUnit = state.tempUnit,
                        accent = style.accent,
                        onEdit = { viewModel.startEdit(record) },
                        onDelete = { pendingDelete = record }
                    )
                }
            }
            item { Text(DISCLAIMER, color = TextSecondary, fontSize = 12.sp) }
        }
    }

    form?.takeIf { it.category == category }?.let { f ->
        RecordFormSheet(f, style.accent, viewModel)
    }

    pendingDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this record?") },
            text = { Text("${record.displayText(state.tempUnit)} · ${formatDateTime(record.timestamp)}") },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(record); pendingDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun LatestCard(category: HealthCategory, latest: HealthRecord?, tempUnit: TempUnit) {
    val style = category.style()
    Card(
        shape = ShapeCard,
        colors = CardDefaults.cardColors(containerColor = style.pastel),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Latest", color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                if (latest == null) {
                    Text("No data", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                } else {
                    Text(latest.displayText(tempUnit), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    latest.detailText()?.let { Text(it, color = TextSecondary, fontSize = 14.sp) }
                    Text(formatDateTime(latest.timestamp), color = TextSecondary, fontSize = 13.sp)
                }
            }
            Icon(style.icon, null, tint = style.accent, modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
private fun EmptyState(category: HealthCategory, onAdd: () -> Unit) {
    val style = category.style()
    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(88.dp).background(style.pastel, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(style.icon, null, tint = style.accent, modifier = Modifier.size(40.dp)) }
        Spacer(Modifier.height(16.dp))
        Text("No records yet", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = TextPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
            "Add your first ${category.title.lowercase()} reading to start tracking.",
            color = TextSecondary,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = style.accent)) {
            Text("Add record")
        }
    }
}

@Composable
private fun HistoryRow(
    record: HealthRecord,
    tempUnit: TempUnit,
    accent: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(record.displayText(tempUnit), fontWeight = FontWeight.SemiBold, color = TextPrimary)
                record.detailText()?.let { Text(it, color = TextSecondary, fontSize = 13.sp) }
                Text(formatDateTime(record.timestamp), color = TextSecondary, fontSize = 12.sp)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Edit", tint = accent) }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Delete", tint = TextSecondary) }
        }
    }
}

/* =============================================================================
 * INTERACTIVE CHART  (tap or drag to inspect a point)
 * ========================================================================== */

private fun chartX(i: Int, n: Int, w: Float, bar: Boolean, pad: Float): Float = when {
    bar -> (w / n) * (i + 0.5f)
    n == 1 -> w / 2f
    else -> pad + (w - 2 * pad) * i / (n - 1)
}

private fun nearestIndex(x: Float, w: Float, n: Int, bar: Boolean, pad: Float): Int =
    (0 until n).minByOrNull { abs(chartX(it, n, w, bar, pad) - x) } ?: 0

@Composable
private fun HealthChart(data: ChartData, accent: Color, modifier: Modifier = Modifier) {
    val points = data.points
    if (points.isEmpty()) {
        Box(modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
            Text("No readings in this period", color = TextSecondary)
        }
        return
    }
    var selected by remember(points) { mutableStateOf<Int?>(null) }
    val sel = selected?.coerceIn(0, points.lastIndex)

    val allY = points.flatMap { listOfNotNull(it.y, it.y2) }
    val maxV = allY.max()
    val minV = if (data.isBar) 0.0 else allY.min()
    val span = (maxV - minV).takeIf { it > 0 } ?: 1.0
    val secondary = accent.copy(alpha = 0.4f)

    Column(modifier) {
        Text(
            text = sel?.let { points[it].label + " · " + (if (points[it].dateOnly) formatDate(points[it].time) else formatDateTime(points[it].time)) }
                ?: "Tap or drag on the chart to inspect",
            color = if (sel != null) TextPrimary else TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (sel != null) FontWeight.Medium else FontWeight.Normal
        )
        Spacer(Modifier.height(8.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .pointerInput(points) {
                    val pad = 16.dp.toPx()
                    detectTapGestures { o ->
                        selected = nearestIndex(o.x, size.width.toFloat(), points.size, data.isBar, pad)
                    }
                }
                .pointerInput(points) {
                    val pad = 16.dp.toPx()
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        selected = nearestIndex(change.position.x, size.width.toFloat(), points.size, data.isBar, pad)
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val vPad = 12.dp.toPx()
            val xPad = 16.dp.toPx()
            val n = points.size
            fun yOf(v: Double): Float = h - vPad - ((v - minV) / span).toFloat() * (h - 2 * vPad)

            repeat(4) { i ->
                val y = vPad + i * (h - 2 * vPad) / 3f
                drawLine(GridColor, Offset(0f, y), Offset(w, y), 1.dp.toPx())
            }

            if (data.isBar) {
                val barW = minOf(24.dp.toPx(), (w / n) * 0.6f)
                points.forEachIndexed { i, p ->
                    val cx = chartX(i, n, w, true, xPad)
                    val top = yOf(p.y)
                    val bottom = h - vPad
                    drawRoundRect(
                        color = if (sel == null || sel == i) accent else accent.copy(alpha = 0.45f),
                        topLeft = Offset(cx - barW / 2, top),
                        size = Size(barW, (bottom - top).coerceAtLeast(2.dp.toPx())),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                }
            } else {
                fun drawSeries(color: Color, valueOf: (ChartPoint) -> Double?) {
                    val path = Path()
                    var started = false
                    points.forEachIndexed { i, p ->
                        val v = valueOf(p) ?: return@forEachIndexed
                        val x = chartX(i, n, w, false, xPad)
                        val y = yOf(v)
                        if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
                    }
                    drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    points.forEachIndexed { i, p ->
                        val v = valueOf(p) ?: return@forEachIndexed
                        drawCircle(color, if (i == sel) 6.dp.toPx() else 3.5.dp.toPx(), Offset(chartX(i, n, w, false, xPad), yOf(v)))
                    }
                }
                if (data.twoSeries) drawSeries(secondary) { it.y2 }
                drawSeries(accent) { it.y }
                if (sel != null) {
                    val x = chartX(sel, n, w, false, xPad)
                    drawLine(accent.copy(alpha = 0.3f), Offset(x, vPad), Offset(x, h - vPad), 1.5.dp.toPx())
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val first = points.first()
            val last = points.last()
            Text(formatDate(first.time), color = TextSecondary, fontSize = 12.sp)
            Text("${formatNumber(minV, 1)} – ${formatNumber(maxV, 1)}", color = TextSecondary, fontSize = 12.sp)
            Text(formatDate(last.time), color = TextSecondary, fontSize = 12.sp)
        }
    }
}

/* =============================================================================
 * ADD / EDIT FORM
 * ========================================================================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordFormSheet(form: RecordFormState, accent: Color, vm: HealthViewModel) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var showBed by remember { mutableStateOf(false) }
    var showWake by remember { mutableStateOf(false) }
    val category = form.category

    ModalBottomSheet(
        onDismissRequest = vm::dismissForm,
        sheetState = sheetState,
        containerColor = CardWhite
    ) {
        Column(
            Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                (if (form.editingId == null) "Add " else "Edit ") + category.title.lowercase() + " record",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            when (category) {
                HealthCategory.WATER ->
                    NumberField("Amount (ml)", form.primary, vm::onPrimaryChange, form.primaryError, false)
                HealthCategory.HEART_RATE ->
                    NumberField("Heart rate (bpm)", form.primary, vm::onPrimaryChange, form.primaryError, false)
                HealthCategory.BLOOD_PRESSURE -> {
                    NumberField("Systolic (mmHg)", form.primary, vm::onPrimaryChange, form.primaryError, false)
                    NumberField("Diastolic (mmHg)", form.secondary, vm::onSecondaryChange, form.secondaryError, false)
                    NumberField("Pulse (bpm, optional)", form.tertiary, vm::onTertiaryChange, form.tertiaryError, false)
                }
                HealthCategory.SLEEP -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { showBed = true }, modifier = Modifier.weight(1f)) {
                            Text("Bedtime  ${clock(form.bedMinutes)}")
                        }
                        OutlinedButton(onClick = { showWake = true }, modifier = Modifier.weight(1f)) {
                            Text("Wake-up  ${clock(form.wakeMinutes)}")
                        }
                    }
                    Text(
                        "Duration: " + durationText(form.sleepDurationMinutes),
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
                HealthCategory.WEIGHT ->
                    NumberField("Weight (kg)", form.primary, vm::onPrimaryChange, form.primaryError, true)
                HealthCategory.GLUCOSE -> {
                    NumberField("Reading (mg/dL)", form.primary, vm::onPrimaryChange, form.primaryError, false)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlucoseType.values().forEach { t ->
                            FilterChip(
                                selected = form.glucoseType == t,
                                onClick = { vm.onGlucoseTypeChange(t) },
                                label = { Text(t.label) }
                            )
                        }
                    }
                }
                HealthCategory.TEMPERATURE -> {
                    NumberField("Temperature (${form.tempUnit.symbol})", form.primary, vm::onPrimaryChange, form.primaryError, true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TempUnit.values().forEach { u ->
                            FilterChip(
                                selected = form.tempUnit == u,
                                onClick = { vm.onFormTempUnitChange(u) },
                                label = { Text(u.symbol) }
                            )
                        }
                    }
                }
                HealthCategory.SPO2 ->
                    NumberField("Oxygen saturation (%)", form.primary, vm::onPrimaryChange, form.primaryError, false)
            }

            // Date (+ time, except sleep which uses the wake-up date)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { showDate = true }, modifier = Modifier.weight(1f)) {
                    Text(if (category == HealthCategory.SLEEP) "Wake date: " + formatDate(form.timestamp) else formatDate(form.timestamp))
                }
                if (category != HealthCategory.SLEEP) {
                    OutlinedButton(onClick = { showTime = true }, modifier = Modifier.weight(1f)) {
                        Text(SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(form.timestamp)))
                    }
                }
            }

            form.generalError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

            Button(
                onClick = vm::save,
                enabled = !form.isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (form.isSaving) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text(if (form.editingId == null) "Save record" else "Save changes")
            }
            TextButton(onClick = vm::dismissForm, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }

    if (showDate) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = localDateToUtcMidnight(form.timestamp))
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { vm.onTimestampChange(mergeDate(form.timestamp, it)) }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }
    if (showTime) {
        TimeDialog(minutesOfDay(form.timestamp), { vm.onTimestampChange(mergeTime(form.timestamp, it)); showTime = false }) { showTime = false }
    }
    if (showBed) TimeDialog(form.bedMinutes, { vm.onBedChange(it); showBed = false }) { showBed = false }
    if (showWake) TimeDialog(form.wakeMinutes, { vm.onWakeChange(it); showWake = false }) { showWake = false }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    error: String?,
    decimal: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initialMinutes: Int, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(initialHour = initialMinutes / 60, initialMinute = initialMinutes % 60, is24Hour = false)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { TimePicker(state = state) }
    )
}

/* =============================================================================
 * DATE / TIME HELPERS
 * ========================================================================== */

private fun formatDateTime(ts: Long): String {
    val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ts))
    return when {
        DateUtils.isToday(ts) -> "Today, $time"
        DateUtils.isToday(ts + DateUtils.DAY_IN_MILLIS) -> "Yesterday, $time"
        else -> SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(ts))
    }
}

private fun formatDate(ts: Long): String = when {
    DateUtils.isToday(ts) -> "Today"
    DateUtils.isToday(ts + DateUtils.DAY_IN_MILLIS) -> "Yesterday"
    else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(ts))
}

private fun clock(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    val h12 = if (h % 12 == 0) 12 else h % 12
    return String.format(Locale.US, "%d:%02d %s", h12, m, if (h < 12) "AM" else "PM")
}

private fun minutesOfDay(ts: Long): Int =
    Calendar.getInstance().apply { timeInMillis = ts }.let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

private fun localDateToUtcMidnight(ts: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = ts }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

private fun mergeDate(oldTs: Long, utcMillis: Long): Long {
    val picked = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    return Calendar.getInstance().apply {
        timeInMillis = oldTs
        set(picked.get(Calendar.YEAR), picked.get(Calendar.MONTH), picked.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

private fun mergeTime(oldTs: Long, minutes: Int): Long =
    Calendar.getInstance().apply {
        timeInMillis = oldTs
        set(Calendar.HOUR_OF_DAY, minutes / 60); set(Calendar.MINUTE, minutes % 60)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis


private val PvOffWhite = Color(0xFFF7F8FA)
private val PvCardWhite = Color.White
private val PvTextPrimary = Color(0xFF1C1F24)
private val PvTextSecondary = Color(0xFF7A808A)
private val PvGrid = Color(0xFFE9ECF0)
private val PvShape = RoundedCornerShape(20.dp)
private const val PV_DISCLAIMER =
    "Readings are for tracking only and are not a diagnosis. Talk to a doctor about any health concerns."

private data class PvCard(
    val title: String,
    val icon: ImageVector,
    val pastel: Color,
    val accent: Color,
    val value: String?,
    val caption: String?,
    val spark: List<Double> = emptyList()
)

private val pvCards = listOf(
    PvCard("Water", Icons.Filled.WaterDrop, Color(0xFFE3F2FD), Color(0xFF3D9BE9),
        "1 750 ml", "Today, 11:20 AM", listOf(1200.0, 1400.0, 1300.0, 1600.0, 1750.0)),
    PvCard("Heart rate", Icons.Filled.Favorite, Color(0xFFFCE4EC), Color(0xFFE85D80),
        "68 bpm", "Today, 9:05 AM", listOf(72.0, 70.0, 74.0, 69.0, 68.0)),
    PvCard("Blood pressure", Icons.Filled.Speed, Color(0xFFFFEBDD), Color(0xFFE8743B),
        "118 / 76 mmHg", "Yesterday, 8:40 PM", listOf(122.0, 120.0, 119.0, 121.0, 118.0)),
    PvCard("Sleep", Icons.Filled.Bedtime, Color(0xFFEDE9FB), Color(0xFF7E6BE0),
        "7 h 20 min", "Yesterday, 11:10 PM", listOf(6.5, 7.0, 6.8, 7.3, 7.2)),
    PvCard("Weight", Icons.Filled.MonitorWeight, Color(0xFFE6F4EA), Color(0xFF43A25E),
        null, null) // demonstrates the empty state
)

/* =============================================================================
 * MOCK SCREENS
 * ========================================================================== */

@Composable
private fun PreviewDashboardScreen() {
    Scaffold(
        containerColor = PvOffWhite,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {},
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Log") },
                containerColor = Color(0xFF3855F9),
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Health", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PvTextPrimary)

            pvCards.forEach { card ->
                PvCategoryCard(card)
            }

            Text(PV_DISCLAIMER, color = PvTextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PvCategoryCard(card: PvCard) {
    Card(
        shape = PvShape,
        colors = CardDefaults.cardColors(containerColor = PvCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(card.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = PvTextPrimary)
                Spacer(Modifier.height(4.dp))
                if (card.value == null) {
                    Text("No data", color = PvTextSecondary, fontSize = 14.sp)
                } else {
                    Text(card.value, color = card.accent, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    card.caption?.let {
                        Text(it, color = PvTextSecondary, fontSize = 12.sp)
                    }
                }
            }
            if (card.spark.size >= 2) {
                PvSparkline(card.spark, card.accent, Modifier.width(64.dp).height(32.dp))
                Spacer(Modifier.width(12.dp))
            }
            Box(
                Modifier
                    .size(52.dp)
                    .background(card.pastel, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(card.icon, contentDescription = null, tint = card.accent)
            }
        }
    }
}

@Composable
private fun PvSparkline(values: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val min = values.min()
        val span = (values.max() - min).takeIf { it > 0 } ?: 1.0
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = stepX * i
            val y = size.height - ((v - min) / span).toFloat() * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path, color,
            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/* ------------------------------- DETAIL ---------------------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreviewDetailScreen() {
    val accent = Color(0xFFE85D80)
    val pastel = Color(0xFFFCE4EC)

    Scaffold(
        containerColor = PvOffWhite,
        topBar = {
            TopAppBar(
                title = { Text("Heart rate", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PvOffWhite)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {},
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add Record") },
                containerColor = accent,
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Latest card
            Card(
                shape = PvShape,
                colors = CardDefaults.cardColors(containerColor = pastel),
                elevation = CardDefaults.cardElevation(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Latest", color = PvTextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("68 bpm", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = PvTextPrimary)
                        Text("Today, 9:05 AM", color = PvTextSecondary, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.Favorite, null, tint = accent, modifier = Modifier.size(40.dp))
                }
            }

            // Range chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("7D" to false, "30D" to true, "90D" to false).forEach { (label, selected) ->
                    FilterChip(
                        selected = selected,
                        onClick = {},
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = pastel,
                            selectedLabelColor = accent
                        )
                    )
                }
            }

            // Chart card
            Card(
                shape = PvShape,
                colors = CardDefaults.cardColors(containerColor = PvCardWhite),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Tap or drag on the chart to inspect",
                        color = PvTextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    PvLineChart(
                        values = listOf(72.0, 70.0, 74.0, 69.0, 71.0, 68.0, 70.0),
                        color = accent,
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("12 May", color = PvTextSecondary, fontSize = 12.sp)
                        Text("65.0 – 74.0", color = PvTextSecondary, fontSize = 12.sp)
                        Text("18 May", color = PvTextSecondary, fontSize = 12.sp)
                    }
                }
            }

            Text("History", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = PvTextPrimary)

            listOf(
                Triple("68 bpm", "Today, 9:05 AM", accent),
                Triple("71 bpm", "Yesterday, 8:15 PM", accent),
                Triple("70 bpm", "16 May, 7:40 AM", accent)
            ).forEach { (value, whenText, _) ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PvCardWhite),
                    elevation = CardDefaults.cardElevation(1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(value, fontWeight = FontWeight.SemiBold, color = PvTextPrimary)
                            Text(whenText, color = PvTextSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = {}) {
                            Icon(Icons.Filled.Edit, "Edit", tint = accent)
                        }
                    }
                }
            }

            Text(PV_DISCLAIMER, color = PvTextSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
private fun PvLineChart(values: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val vPad = 12.dp.toPx()
        val xPad = 16.dp.toPx()
        val minV = values.min()
        val maxV = values.max()
        val span = (maxV - minV).takeIf { it > 0 } ?: 1.0
        val n = values.size

        repeat(4) { i ->
            val y = vPad + i * (h - 2 * vPad) / 3f
            drawLine(PvGrid, Offset(0f, y), Offset(w, y), 1.dp.toPx())
        }

        fun xOf(i: Int) = if (n == 1) w / 2f else xPad + (w - 2 * xPad) * i / (n - 1)
        fun yOf(v: Double) = h - vPad - ((v - minV) / span).toFloat() * (h - 2 * vPad)

        val path = Path()
        values.forEachIndexed { i, v ->
            if (i == 0) path.moveTo(xOf(i), yOf(v)) else path.lineTo(xOf(i), yOf(v))
        }
        drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        values.forEachIndexed { i, v ->
            drawCircle(color, 3.5.dp.toPx(), Offset(xOf(i), yOf(v)))
        }
    }
}

/* =============================================================================
 * @Preview ENTRY POINTS
 * ========================================================================== */

@Preview(name = "Health – Dashboard", showBackground = true, backgroundColor = 0xFFF7F8FA, widthDp = 400, heightDp = 900)
@Composable
private fun HealthDashboardPreview() {
    PreviewDashboardScreen()
}

@Preview(name = "Health – Detail", showBackground = true, backgroundColor = 0xFFF7F8FA, widthDp = 400, heightDp = 900)
@Composable
private fun HealthDetailPreview() {
    PreviewDetailScreen()
}

@Preview(name = "Health – Card", showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 360, heightDp = 120)
@Composable
private fun HealthCategoryCardPreview() {
    PvCategoryCard(pvCards.first())
}