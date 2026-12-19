package com.example.tbankclone

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun OperationsAnalyticsScreen(
    transactions: List<Transaction>,
    onBack: () -> Unit
) {
    val colors = TBankTheme.colors
    var showIncome by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val palette = remember {
        listOf(
            Color(0xFF428BF9),
            Color(0xFFFFB800),
            Color(0xFF00B92D),
            Color(0xFF9B51E0),
            Color(0xFFFF6B35),
            Color(0xFF00B4D8)
        )
    }

    val modeTransactions = remember(transactions, showIncome) {
        transactions.filter { it.isIncome == showIncome }
    }

    val totalAmount = remember(modeTransactions) {
        modeTransactions.sumOf { it.amount }
    }

    val slices = remember(modeTransactions, totalAmount) {
        if (totalAmount <= 0.0) {
            emptyList()
        } else {
            modeTransactions
                .groupBy { it.category }
                .entries
                .sortedByDescending { entry -> entry.value.sumOf { it.amount } }
                .mapIndexed { idx, (category, list) ->
                    val sum = list.sumOf { it.amount }
                    CategorySlice(
                        name = category,
                        amount = sum,
                        fraction = (sum / totalAmount).toFloat(),
                        color = palette[idx % palette.size]
                    )
                }
        }
    }

    val filteredTransactions = remember(modeTransactions, selectedCategory) {
        if (selectedCategory == null) modeTransactions
        else modeTransactions.filter { it.category == selectedCategory }
    }

    val groupedTransactions = remember(filteredTransactions) {
        filteredTransactions.groupBy { it.dateGroup }
    }

    val selectedSlice = slices.find { it.name == selectedCategory }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Все операции",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Декабрь",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OperationsModeToggle(
                    showIncome = showIncome,
                    onToggle = { nextIncome ->
                        showIncome = nextIncome
                        selectedCategory = null
                    }
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        InteractiveDonutChart(
                            slices = slices,
                            selectedCategory = selectedCategory,
                            centerTitle = selectedSlice?.name ?: if (showIncome) "Пополнения" else "Траты",
                            centerAmount = selectedSlice?.amount ?: totalAmount
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            items(slices) { slice ->
                                val isSelected = slice.name == selectedCategory
                                CategoryFilterChip(
                                    slice = slice,
                                    isSelected = isSelected,
                                    onClick = {
                                        selectedCategory = if (isSelected) null else slice.name
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (groupedTransactions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Операций за период нет",
                            color = colors.textSecondary,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                groupedTransactions.forEach { (dateLabel, list) ->
                    item {
                        Text(
                            text = dateLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary
                        )
                    }
                    items(list) { tx ->
                        TBankTransactionRow(transaction = tx)
                    }
                }
            }
        }
    }
}

@Composable
fun OperationsModeToggle(
    showIncome: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.searchBackground)
            .padding(4.dp)
    ) {
        val tabs = listOf(Pair("Расходы", false), Pair("Пополнения", true))
        tabs.forEach { (label, incomeFlag) ->
            val isActive = showIncome == incomeFlag
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isActive) colors.surface else Color.Transparent)
                    .clickable { onToggle(incomeFlag) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isActive) colors.textPrimary else colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun InteractiveDonutChart(
    slices: List<CategorySlice>,
    selectedCategory: String?,
    centerTitle: String,
    centerAmount: Double
) {
    val colors = TBankTheme.colors
    val animatedStrokes = slices.map { slice ->
        val isSelected = selectedCategory == slice.name
        animateDpAsState(
            targetValue = if (isSelected) 28.dp else 20.dp,
            label = "stroke_${slice.name}"
        ).value
    }

    Box(
        modifier = Modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val baseStrokePx = 28.dp.toPx()
            val inset = baseStrokePx / 2f
            val arcSize = Size(size.width - baseStrokePx, size.height - baseStrokePx)
            val topLeft = Offset(inset, inset)

            if (slices.isEmpty()) {
                drawArc(
                    color = colors.surfaceElevated,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 20.dp.toPx())
                )
            } else {
                var startAngle = -90f
                val gapAngle = if (slices.size > 1) 4f else 0f
                slices.forEachIndexed { index, slice ->
                    val sweep = (slice.fraction * 360f - gapAngle).coerceAtLeast(2f)
                    val isDimmed = selectedCategory != null && selectedCategory != slice.name
                    val strokePx = animatedStrokes[index].toPx()
                    drawArc(
                        color = if (isDimmed) slice.color.copy(alpha = 0.25f) else slice.color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                    )
                    startAngle += slice.fraction * 360f
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                fontSize = 13.sp,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatRubles(centerAmount),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
fun CategoryFilterChip(
    slice: CategorySlice,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    val percent = (slice.fraction * 100f).roundToInt()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) slice.color.copy(alpha = 0.18f) else colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(slice.color)
        )
        Text(
            text = "${slice.name} $percent%",
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = colors.textPrimary
        )
    }
}
