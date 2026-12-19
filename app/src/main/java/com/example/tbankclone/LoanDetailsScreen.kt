package com.example.tbankclone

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val EARLY_PRESET_SMALL = 10_000.0
private const val EARLY_PRESET_MEDIUM = 25_000.0
private const val EARLY_PRESET_LARGE = 50_000.0
private const val COLLAPSED_SCHEDULE_ITEMS = 6

@Composable
internal fun LoanDetailsScreen(
    loan: ActiveLoan,
    cards: List<BankCard>,
    onBack: () -> Unit,
    onPayInstallment: (String) -> String?,
    onEarlyRepay: (String, Double, EarlyRepaymentStrategy) -> String?
) {
    val colors = TBankTheme.colors
    val schedule = remember(loan) { LoanCalculator.buildActiveLoanSchedule(loan) }
    var showPaySheet by remember { mutableStateOf(false) }
    var showEarlySheet by remember { mutableStateOf(false) }
    var showConditionsSheet by remember { mutableStateOf(false) }
    var showAllSchedule by remember { mutableStateOf(false) }

    val progress = ((loan.originalAmount - loan.remainingPrincipal) / loan.originalAmount.coerceAtLeast(1.0))
        .toFloat()
        .coerceIn(0f, 1f)
    val visibleSchedule = if (showAllSchedule) schedule else schedule.take(COLLAPSED_SCHEDULE_ITEMS)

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
                        text = loan.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Договор ${loan.contractNumber}",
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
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
                                    text = "Остаток долга",
                                    fontSize = 13.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = formatRubles(loan.remainingPrincipal),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.yellow)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${formatRate(loan.annualRatePercent)}%",
                                    color = Color(0xFF1C1C1E),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = colors.green,
                            trackColor = colors.surfaceElevated
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Внесено ${loan.paidMonths} из ${loan.totalTermMonths} платежей",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                            Text(
                                text = "Сумма: ${formatRubles(loan.originalAmount)}",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }

                        if (loan.earlyRepaymentsTotal > 0.0) {
                            Text(
                                text = "Досрочно погашено: ${formatRubles(loan.earlyRepaymentsTotal)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.green
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CardCircleAction(
                        label = "Оплатить",
                        icon = Icons.Rounded.Payments,
                        containerColor = colors.blue,
                        iconTint = Color.White,
                        onClick = { showPaySheet = true }
                    )
                    CardCircleAction(
                        label = "Досрочно",
                        icon = Icons.Rounded.FastForward,
                        containerColor = colors.surface,
                        iconTint = colors.textPrimary,
                        onClick = { showEarlySheet = true }
                    )
                    CardCircleAction(
                        label = "Условия",
                        icon = Icons.Rounded.Description,
                        containerColor = colors.surface,
                        iconTint = colors.textPrimary,
                        onClick = { showConditionsSheet = true }
                    )
                    CardCircleAction(
                        label = if (showAllSchedule) "Свернуть" else "Весь график",
                        icon = Icons.Rounded.CalendarMonth,
                        containerColor = colors.surface,
                        iconTint = colors.textPrimary,
                        onClick = { showAllSchedule = !showAllSchedule }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "График платежей",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Осталось ${schedule.size} мес.",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }

            items(visibleSchedule, key = { it.monthNumber }) { item ->
                LoanScheduleRowCard(item = item)
            }

            if (schedule.size > COLLAPSED_SCHEDULE_ITEMS) {
                item {
                    OutlinedButton(
                        onClick = { showAllSchedule = !showAllSchedule },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (showAllSchedule) {
                                "Показать ближайшие платежи"
                            } else {
                                "Показать все ${schedule.size} платежей"
                            },
                            color = colors.blue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showPaySheet) {
        LoanRegularPaymentSheet(
            loan = loan,
            cards = cards,
            onDismiss = { showPaySheet = false },
            onConfirm = { cardId ->
                val err = onPayInstallment(cardId)
                if (err == null) showPaySheet = false
                err
            }
        )
    }

    if (showEarlySheet) {
        EarlyRepaymentBottomSheet(
            loan = loan,
            cards = cards,
            onDismiss = { showEarlySheet = false },
            onConfirm = { cardId, amount, strategy ->
                val err = onEarlyRepay(cardId, amount, strategy)
                if (err == null) showEarlySheet = false
                err
            }
        )
    }

    if (showConditionsSheet) {
        LoanConditionsBottomSheet(
            loan = loan,
            onDismiss = { showConditionsSheet = false }
        )
    }
}

@Composable
private fun LoanScheduleRowCard(item: LoanScheduleItem) {
    val colors = TBankTheme.colors
    val isUpcoming = item.status == LoanPaymentStatus.UPCOMING

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isUpcoming) colors.blue.copy(alpha = 0.16f)
                            else colors.surfaceElevated
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.monthNumber.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUpcoming) colors.blue else colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.dateLabel,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        if (isUpcoming) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(colors.yellow)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "Ближайший",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1C1C1E)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Долг ${formatRubles(item.principalPart)} • % ${formatRubles(item.interestPart)}",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRubles(item.totalPayment),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "ост. ${formatRubles(item.remainingBalance)}",
                    fontSize = 11.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoanRegularPaymentSheet(
    loan: ActiveLoan,
    cards: List<BankCard>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> String?
) {
    val colors = TBankTheme.colors
    val nextItem = remember(loan) { LoanCalculator.buildActiveLoanSchedule(loan).firstOrNull() }
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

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
                text = "Внести ежемесячный платёж",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            if (nextItem != null) {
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
                            Text("Сумма к оплате", fontSize = 13.sp, color = colors.textSecondary)
                            Text(
                                text = formatRubles(nextItem.totalPayment),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Основной долг", fontSize = 12.sp, color = colors.textSecondary)
                            Text(formatRubles(nextItem.principalPart), fontSize = 12.sp, color = colors.textPrimary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Проценты", fontSize = 12.sp, color = colors.textSecondary)
                            Text(formatRubles(nextItem.interestPart), fontSize = 12.sp, color = colors.textPrimary)
                        }
                    }
                }
            }

            Text(
                text = "Счёт списания",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )

            CardPickerRow(
                cards = cards,
                selectedCardId = selectedCardId,
                onSelectCard = {
                    selectedCardId = it
                    errorText = null
                }
            )

            errorText?.let { err ->
                Text(text = err, color = colors.red, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = { errorText = onConfirm(selectedCardId) },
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
                    text = "Оплатить ${formatRubles(nextItem?.totalPayment ?: loan.monthlyPayment)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EarlyRepaymentBottomSheet(
    loan: ActiveLoan,
    cards: List<BankCard>,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, EarlyRepaymentStrategy) -> String?
) {
    val colors = TBankTheme.colors
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "") }
    var amountText by remember { mutableStateOf(EARLY_PRESET_MEDIUM.toInt().toString()) }
    var strategy by remember { mutableStateOf(EarlyRepaymentStrategy.REDUCE_PAYMENT) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val preview = remember(loan, parsedAmount, strategy) {
        LoanCalculator.previewEarlyRepayment(loan, parsedAmount, strategy)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Досрочное погашение",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.searchBackground)
                    .padding(4.dp)
            ) {
                EarlyRepaymentStrategy.entries.forEach { option ->
                    val active = option == strategy
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) colors.surface else Color.Transparent)
                            .clickable { strategy = option }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) colors.textPrimary else colors.textSecondary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorText = null
                },
                label = { Text("Сумма погашения, ₽") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val presets = listOf(
                    Pair("10 000 ₽", EARLY_PRESET_SMALL),
                    Pair("25 000 ₽", EARLY_PRESET_MEDIUM),
                    Pair("50 000 ₽", EARLY_PRESET_LARGE),
                    Pair("Полностью", loan.remainingPrincipal)
                )
                items(presets) { (label, value) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceElevated)
                            .clickable { amountText = value.toInt().toString() }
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

            if (parsedAmount > 0.0) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceElevated
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (preview.closesLoan) {
                            Text(
                                text = "Кредит будет полностью закрыт",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.green
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Новый платёж", fontSize = 13.sp, color = colors.textSecondary)
                                Text(
                                    text = formatRubles(preview.newMonthlyPayment),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Останется срок", fontSize = 13.sp, color = colors.textSecondary)
                                Text(
                                    text = formatTermLabel(preview.newRemainingMonths),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Экономия на процентах", fontSize = 13.sp, color = colors.textSecondary)
                            Text(
                                text = "+${formatRubles(preview.interestSaved)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.green
                            )
                        }
                    }
                }
            }

            CardPickerRow(
                cards = cards,
                selectedCardId = selectedCardId,
                onSelectCard = {
                    selectedCardId = it
                    errorText = null
                }
            )

            errorText?.let { err ->
                Text(text = err, color = colors.red, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Button(
                onClick = { errorText = onConfirm(selectedCardId, parsedAmount, strategy) },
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
                    text = if (preview.closesLoan) "Закрыть кредит" else "Погасить досрочно",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanConditionsBottomSheet(
    loan: ActiveLoan,
    onDismiss: () -> Unit
) {
    val colors = TBankTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Условия договора",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            ConditionRow("Номер договора", loan.contractNumber)
            ConditionRow("Программа", loan.type.displayTitle)
            ConditionRow("Сумма при выдаче", formatRubles(loan.originalAmount))
            ConditionRow("Процентная ставка", "${formatRate(loan.annualRatePercent)}% годовых")
            ConditionRow("Срок кредита", formatTermLabel(loan.totalTermMonths))
            ConditionRow("Дата платежа", "${loan.paymentDayOfMonth}-е число каждого месяца")
            ConditionRow("Финансовая защита", if (loan.hasInsurance) "Подключена" else "Не подключена")
        }
    }
}

@Composable
private fun ConditionRow(label: String, value: String) {
    val colors = TBankTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceElevated)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = colors.textSecondary)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
    }
}
