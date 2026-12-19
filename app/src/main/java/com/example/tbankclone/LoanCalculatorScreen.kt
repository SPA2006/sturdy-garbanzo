package com.example.tbankclone

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private const val AMOUNT_STEP_RUBLES = 10_000.0
private const val PREVIEW_SCHEDULE_MONTHS_LIMIT = 3
private const val DEFAULT_CALCULATOR_AMOUNT = 300_000.0
private const val DEFAULT_CALCULATOR_TERM = 24
private const val DEFAULT_PREVIEW_PAYMENT_DAY = 19
private const val MIN_RATIO_WEIGHT = 0.05f

@Composable
internal fun LoanCalculatorScreen(
    selectedType: LoanType,
    cards: List<BankCard>,
    onTypeChange: (LoanType) -> Unit,
    onBack: () -> Unit,
    onSubmitLoan: (LoanType, Double, Int, Boolean, String) -> String?
) {
    val colors = TBankTheme.colors
    var amount by remember(selectedType) {
        mutableDoubleStateOf(
            DEFAULT_CALCULATOR_AMOUNT.coerceIn(selectedType.minAmount, selectedType.maxAmount)
        )
    }
    var termMonths by remember(selectedType) {
        mutableIntStateOf(
            DEFAULT_CALCULATOR_TERM.coerceIn(selectedType.minTermMonths, selectedType.maxTermMonths)
        )
    }
    var hasInsurance by remember { mutableStateOf(true) }
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val effectiveRate = remember(selectedType, hasInsurance) {
        LoanCalculator.effectiveAnnualRate(selectedType.baseRatePercent, hasInsurance)
    }
    val monthlyPayment = remember(amount, effectiveRate, termMonths) {
        LoanCalculator.calculateMonthlyPayment(amount, effectiveRate, termMonths)
    }
    val totalInterest = remember(amount, effectiveRate, termMonths) {
        LoanCalculator.calculateTotalInterest(amount, effectiveRate, termMonths)
    }
    val totalPayout = LoanCalculator.roundMoney(amount + totalInterest)
    val previewSchedule = remember(amount, effectiveRate, termMonths, monthlyPayment) {
        LoanCalculator.buildScheduleFromState(
            remainingPrincipal = amount,
            annualRatePercent = effectiveRate,
            remainingMonths = termMonths,
            monthlyPayment = monthlyPayment,
            startMonthNumber = 1,
            paymentDayOfMonth = DEFAULT_PREVIEW_PAYMENT_DAY,
            startCalendarMonthIndex = 0
        ).take(PREVIEW_SCHEDULE_MONTHS_LIMIT)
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
                        text = selectedType.displayTitle,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Расчёт условий и оформление",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LoanType.entries) { type ->
                        val active = type == selectedType
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) colors.blue else colors.surface)
                                .clickable {
                                    onTypeChange(type)
                                    errorText = null
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = type.shortLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else colors.textPrimary
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "Сумма кредита",
                                    fontSize = 13.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = formatRubles(amount),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            Slider(
                                value = amount.toFloat(),
                                onValueChange = { raw ->
                                    val stepped = (raw / AMOUNT_STEP_RUBLES).roundToInt() * AMOUNT_STEP_RUBLES
                                    amount = stepped.coerceIn(selectedType.minAmount, selectedType.maxAmount)
                                },
                                valueRange = selectedType.minAmount.toFloat()..selectedType.maxAmount.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = colors.blue,
                                    activeTrackColor = colors.blue,
                                    inactiveTrackColor = colors.surfaceElevated
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatRubles(selectedType.minAmount),
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = formatRubles(selectedType.maxAmount),
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        HorizontalDivider(color = colors.divider)

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = "Срок кредита",
                                    fontSize = 13.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = formatTermLabel(termMonths),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            Slider(
                                value = termMonths.toFloat(),
                                onValueChange = { raw ->
                                    termMonths = raw.roundToInt().coerceIn(
                                        selectedType.minTermMonths,
                                        selectedType.maxTermMonths
                                    )
                                },
                                valueRange = selectedType.minTermMonths.toFloat()..selectedType.maxTermMonths.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = colors.blue,
                                    activeTrackColor = colors.blue,
                                    inactiveTrackColor = colors.surfaceElevated
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatTermLabel(selectedType.minTermMonths),
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = formatTermLabel(selectedType.maxTermMonths),
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        HorizontalDivider(color = colors.divider)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Финансовая защита",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Снижает ставку на ${formatRate(LoanCalculator.INSURANCE_RATE_DISCOUNT_PERCENT)}%",
                                    fontSize = 12.sp,
                                    color = colors.green
                                )
                            }
                            Switch(
                                checked = hasInsurance,
                                onCheckedChange = { hasInsurance = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.blue
                                )
                            )
                        }
                    }
                }
            }

            item {
                LoanCalculationSummaryCard(
                    monthlyPayment = monthlyPayment,
                    effectiveRate = effectiveRate,
                    principal = amount,
                    totalInterest = totalInterest,
                    totalPayout = totalPayout
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Куда зачислить деньги",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    CardPickerRow(
                        cards = cards,
                        selectedCardId = selectedCardId,
                        onSelectCard = { selectedCardId = it }
                    )
                }
            }

            if (previewSchedule.isNotEmpty()) {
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
                            Text(
                                text = "Первые платежи по графику",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            previewSchedule.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${row.monthNumber}-й платёж • ${row.dateLabel}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "Долг ${formatRubles(row.principalPart)} • % ${formatRubles(row.interestPart)}",
                                            fontSize = 11.sp,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Text(
                                        text = formatRubles(row.totalPayment),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                }
                                if (idx < previewSchedule.lastIndex) {
                                    HorizontalDivider(color = colors.divider)
                                }
                            }
                        }
                    }
                }
            }

            errorText?.let { err ->
                item {
                    Text(
                        text = err,
                        color = colors.red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        errorText = onSubmitLoan(
                            selectedType,
                            amount,
                            termMonths,
                            hasInsurance,
                            selectedCardId
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.yellow,
                        contentColor = Color(0xFF1C1C1E)
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Text(
                        text = "Оформить и получить ${formatRubles(amount)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanCalculationSummaryCard(
    monthlyPayment: Double,
    effectiveRate: Double,
    principal: Double,
    totalInterest: Double,
    totalPayout: Double
) {
    val colors = TBankTheme.colors
    val safeTotal = totalPayout.coerceAtLeast(1.0)
    val principalRatio = (principal / safeTotal).toFloat().coerceIn(MIN_RATIO_WEIGHT, 1f - MIN_RATIO_WEIGHT)
    val interestRatio = (1f - principalRatio).coerceAtLeast(MIN_RATIO_WEIGHT)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Ежемесячный платёж",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                    Text(
                        text = formatRubles(monthlyPayment),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.blue.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Ставка ${formatRate(effectiveRate)}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.blue
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(principalRatio)
                        .fillMaxHeight()
                        .background(colors.blue)
                )
                Box(
                    modifier = Modifier
                        .weight(interestRatio)
                        .fillMaxHeight()
                        .background(colors.yellow)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Переплата",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Text(
                        text = formatRubles(totalInterest),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Итого к возврату",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Text(
                        text = formatRubles(totalPayout),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
internal fun CardPickerRow(
    cards: List<BankCard>,
    selectedCardId: String,
    onSelectCard: (String) -> Unit
) {
    val colors = TBankTheme.colors
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(cards) { card ->
            val isSelected = card.id == selectedCardId
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectCard(card.id) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) colors.yellow.copy(alpha = 0.28f) else colors.surfaceElevated
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = "${card.title} •• ${card.lastFourDigits}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = formatRubles(card.balance),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}
