package com.example.tbankclone

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private const val INCOME_PRESET_LOW = 80_000.0
private const val INCOME_PRESET_MID = 150_000.0
private const val INCOME_PRESET_HIGH = 250_000.0
private const val DEGREES_TO_RADIANS = Math.PI / 180.0
private const val INACTIVE_ARC_ALPHA = 0.30f
private const val INACTIVE_BAR_ALPHA = 0.22f
private const val PERCENT_FLOAT_DIVISOR = 100f

@Composable
internal fun CreditRatingHubCard(
    score: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    val clampedScore = CreditHealthCalculator.clampScore(score)
    val zone = remember(clampedScore) { CreditHealthCalculator.resolveRatingZone(clampedScore) }

    Surface(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "Кредитный\nрейтинг",
                    fontSize = 14.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = clampedScore.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "/ ${CreditHealthCalculator.MAX_CREDIT_SCORE}",
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                FourZoneRatingBar(activeZone = zone)
                Text(
                    text = zone.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = zone.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FourZoneRatingBar(activeZone: CreditRatingZone) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        CreditRatingZone.entries.forEach { zone ->
            val isReached = zone.ordinal <= activeZone.ordinal
            Box(
                modifier = Modifier
                    .weight(zone.scoreSpan.toFloat())
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (isReached) zone.color else zone.color.copy(alpha = INACTIVE_BAR_ALPHA)
                    )
            )
        }
    }
}

@Composable
internal fun DebtBurdenHubCard(
    summary: DebtBurdenSummary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    val ratioFraction = ((summary.ratioPercent ?: 0) / PERCENT_FLOAT_DIVISOR).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "Нагрузка\nна бюджет",
                    fontSize = 14.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = summary.ratioPercent?.let { "$it%" } ?: "Нет дохода",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1
                )
                LinearProgressIndicator(
                    progress = { ratioFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = summary.level.color,
                    trackColor = colors.surfaceElevated
                )
                Text(
                    text = if (summary.monthlyIncome == null) {
                        "Указать доход"
                    } else {
                        summary.level.label
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (summary.monthlyIncome == null) colors.blue else summary.level.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun CreditRatingDetailsScreen(
    score: Int,
    loans: List<ActiveLoan>,
    monthlyIncome: Double?,
    onBack: () -> Unit,
    onOpenIncomeEditor: () -> Unit
) {
    val colors = TBankTheme.colors
    val clampedScore = CreditHealthCalculator.clampScore(score)
    val zone = remember(clampedScore) { CreditHealthCalculator.resolveRatingZone(clampedScore) }
    val factors = remember(loans, monthlyIncome) {
        CreditHealthCalculator.buildRatingFactors(loans, monthlyIncome)
    }

    val tips = remember {
        listOf(
            "Вносите платежи по кредитам и картам минимум за 1–2 дня до даты списания",
            "Держите долговую нагрузку ниже 30% от ежемесячного дохода",
            "Не подавайте несколько заявок на кредит одновременно в разные банки"
        )
    }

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
                        text = "Кредитный рейтинг",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Оценка по данным БКИ",
                        fontSize = 12.sp,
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FourZoneRatingArcGauge(score = clampedScore, zone = zone)
                        Text(
                            text = zone.summary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = colors.textSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CreditRatingZone.entries.forEach { item ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(item.color)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.rangeLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (item == zone) FontWeight.Bold else FontWeight.Normal,
                                        color = if (item == zone) colors.textPrimary else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Что влияет на рейтинг",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (monthlyIncome == null) "Указать доход" else "Изменить доход",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.blue,
                        modifier = Modifier.clickable(onClick = onOpenIncomeEditor)
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        factors.forEachIndexed { idx, factor ->
                            RatingFactorRow(factor = factor)
                            if (idx < factors.lastIndex) {
                                HorizontalDivider(
                                    color = colors.divider,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Как сохранить и повысить балл",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        tips.forEach { tip ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = colors.yellow,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Text(
                                    text = tip,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FourZoneRatingArcGauge(
    score: Int,
    zone: CreditRatingZone
) {
    val colors = TBankTheme.colors
    val segments = remember { CreditHealthCalculator.buildRatingArcSegments() }
    val markerAngleDeg = remember(score, segments) {
        CreditHealthCalculator.calculateMarkerAngleDegrees(score, segments)
    }

    Box(
        modifier = Modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 14.dp.toPx()
            val inset = strokePx
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            segments.forEach { segment ->
                val alpha = if (segment.zone == zone) 1f else INACTIVE_ARC_ALPHA
                drawArc(
                    color = segment.zone.color.copy(alpha = alpha),
                    startAngle = segment.startAngle,
                    sweepAngle = segment.sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            val markerAngleRad = markerAngleDeg * DEGREES_TO_RADIANS
            val radius = arcSize.width / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val markerCenter = Offset(
                x = center.x + (radius * cos(markerAngleRad)).toFloat(),
                y = center.y + (radius * sin(markerAngleRad)).toFloat()
            )
            drawCircle(
                color = colors.surface,
                radius = 11.dp.toPx(),
                center = markerCenter
            )
            drawCircle(
                color = zone.color,
                radius = 7.dp.toPx(),
                center = markerCenter
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = score.toString(),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(zone.color.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = zone.label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = zone.color
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "из ${CreditHealthCalculator.MAX_CREDIT_SCORE}",
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun RatingFactorRow(factor: CreditRatingFactor) {
    val colors = TBankTheme.colors
    val impactColor = when (factor.impact) {
        CreditRatingFactorImpact.POSITIVE -> colors.green
        CreditRatingFactorImpact.NEUTRAL -> colors.blue
        CreditRatingFactorImpact.NEGATIVE -> colors.red
    }
    val impactIcon = when (factor.impact) {
        CreditRatingFactorImpact.POSITIVE -> Icons.Rounded.CheckCircle
        CreditRatingFactorImpact.NEUTRAL -> Icons.Rounded.Info
        CreditRatingFactorImpact.NEGATIVE -> Icons.Rounded.Warning
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = impactIcon,
            contentDescription = null,
            tint = impactColor,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = factor.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = factor.valueText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = impactColor
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = factor.description,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = colors.textSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonthlyIncomeBottomSheet(
    currentIncome: Double?,
    loans: List<ActiveLoan>,
    onDismiss: () -> Unit,
    onSaveIncome: (Double?) -> String?
) {
    val colors = TBankTheme.colors
    var incomeText by remember(currentIncome) {
        mutableStateOf(currentIncome?.toInt()?.toString() ?: "")
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedIncome = incomeText.replace(" ", "").replace(",", ".").toDoubleOrNull()
    val previewBurden = remember(loans, parsedIncome) {
        CreditHealthCalculator.calculateDebtBurden(loans, parsedIncome)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Долговая нагрузка",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Text(
                text = "Укажите ежемесячный доход после вычета налогов, чтобы рассчитать нагрузку на бюджет",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = colors.textSecondary
            )

            OutlinedTextField(
                value = incomeText,
                onValueChange = {
                    incomeText = it
                    errorText = null
                },
                label = { Text("Ежемесячный доход, ₽") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val presets = listOf(
                    Pair("80 000 ₽", INCOME_PRESET_LOW),
                    Pair("150 000 ₽", INCOME_PRESET_MID),
                    Pair("250 000 ₽", INCOME_PRESET_HIGH)
                )
                items(presets) { (label, value) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceElevated)
                            .clickable {
                                incomeText = value.toInt().toString()
                                errorText = null
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.blue
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceElevated
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Платежи по кредитам", fontSize = 13.sp, color = colors.textSecondary)
                        Text(
                            text = "${formatRubles(previewBurden.monthlyDebtPayment)} / мес",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Оценка нагрузки", fontSize = 13.sp, color = colors.textSecondary)
                        Text(
                            text = previewBurden.ratioPercent?.let {
                                "$it% • ${previewBurden.level.label}"
                            } ?: previewBurden.level.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = previewBurden.level.color
                        )
                    }
                    Text(
                        text = previewBurden.level.hint,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }

            errorText?.let { err ->
                Text(
                    text = err,
                    color = colors.red,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = {
                    val valueToSave = if (incomeText.isBlank()) null else (parsedIncome ?: 0.0)
                    errorText = onSaveIncome(valueToSave)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.yellow,
                    contentColor = Color(0xFF1C1C1E)
                )
            ) {
                Text(
                    text = "Сохранить",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
