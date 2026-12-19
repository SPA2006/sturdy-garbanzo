package com.example.tbankclone

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

private enum class CreditsDestination {
    HUB,
    RATING_DETAILS,
    CALCULATOR
}

@Composable
fun TBankCreditsScreen(
    loans: List<ActiveLoan>,
    cards: List<BankCard>,
    creditScore: Int,
    preApprovedLimit: Double,
    monthlyIncome: Double?,
    startInCalculator: Boolean = false,
    onBack: () -> Unit,
    onUpdateMonthlyIncome: (Double?) -> String?,
    onPayInstallment: (String, String) -> String?,
    onEarlyRepay: (String, String, Double, EarlyRepaymentStrategy) -> String?,
    onApplyLoan: (LoanType, Double, Int, Boolean, String) -> String?
) {
    var destination by remember {
        mutableStateOf(if (startInCalculator) CreditsDestination.CALCULATOR else CreditsDestination.HUB)
    }
    var openedLoanId by remember { mutableStateOf<String?>(null) }
    var calculatorLoanType by remember { mutableStateOf(LoanType.CASH) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var payingLoan by remember { mutableStateOf<ActiveLoan?>(null) }
    var showIncomeSheet by remember { mutableStateOf(false) }

    val openedLoan = loans.find { it.id == openedLoanId }
    BackHandler(enabled = openedLoan != null || destination != CreditsDestination.HUB) {
        when {
            openedLoan != null -> openedLoanId = null
            destination == CreditsDestination.CALCULATOR && startInCalculator -> onBack()
            else -> destination = CreditsDestination.HUB
        }
    }

    if (openedLoan != null) {
        LoanDetailsScreen(
            loan = openedLoan,
            cards = cards,
            onBack = { openedLoanId = null },
            onPayInstallment = { cardId ->
                val err = onPayInstallment(openedLoan.id, cardId)
                if (err == null) {
                    statusBanner = "Ежемесячный платёж по «${openedLoan.title}» проведён"
                }
                err
            },
            onEarlyRepay = { cardId, amount, strategy ->
                val applied = min(amount, openedLoan.remainingPrincipal)
                val err = onEarlyRepay(openedLoan.id, cardId, amount, strategy)
                if (err == null) {
                    statusBanner = "Досрочное погашение на ${formatRubles(applied)} выполнено"
                }
                err
            }
        )
        return
    }

    when (destination) {
        CreditsDestination.RATING_DETAILS -> {
            CreditRatingDetailsScreen(
                score = creditScore,
                loans = loans,
                monthlyIncome = monthlyIncome,
                onBack = { destination = CreditsDestination.HUB },
                onOpenIncomeEditor = { showIncomeSheet = true }
            )
        }
        CreditsDestination.CALCULATOR -> {
            LoanCalculatorScreen(
                selectedType = calculatorLoanType,
                cards = cards,
                onTypeChange = { calculatorLoanType = it },
                onBack = {
                    if (startInCalculator) {
                        onBack()
                    } else {
                        destination = CreditsDestination.HUB
                    }
                },
                onSubmitLoan = { type, amount, term, hasInsurance, cardId ->
                    val err = onApplyLoan(type, amount, term, hasInsurance, cardId)
                    if (err == null) {
                        statusBanner = "${type.displayTitle} на ${formatRubles(amount)} зачислен на карту"
                        destination = CreditsDestination.HUB
                    }
                    err
                }
            )
        }
        CreditsDestination.HUB -> {
            CreditsHubScreen(
                loans = loans,
                creditScore = creditScore,
                preApprovedLimit = preApprovedLimit,
                monthlyIncome = monthlyIncome,
                statusBanner = statusBanner,
                onDismissBanner = { statusBanner = null },
                onBack = onBack,
                onOpenRatingDetails = { destination = CreditsDestination.RATING_DETAILS },
                onOpenIncomeEditor = { showIncomeSheet = true },
                onOpenLoanDetails = { openedLoanId = it },
                onQuickPayLoan = { payingLoan = it },
                onOpenCalculator = { type ->
                    calculatorLoanType = type
                    destination = CreditsDestination.CALCULATOR
                }
            )
        }
    }

    payingLoan?.let { loan ->
        LoanRegularPaymentSheet(
            loan = loan,
            cards = cards,
            onDismiss = { payingLoan = null },
            onConfirm = { cardId ->
                val err = onPayInstallment(loan.id, cardId)
                if (err == null) {
                    statusBanner = "Ежемесячный платёж успешно списан"
                    payingLoan = null
                }
                err
            }
        )
    }

    if (showIncomeSheet) {
        MonthlyIncomeBottomSheet(
            currentIncome = monthlyIncome,
            loans = loans,
            onDismiss = { showIncomeSheet = false },
            onSaveIncome = { newIncome ->
                val err = onUpdateMonthlyIncome(newIncome)
                if (err == null) {
                    showIncomeSheet = false
                }
                err
            }
        )
    }
}

@Composable
private fun CreditsHubScreen(
    loans: List<ActiveLoan>,
    creditScore: Int,
    preApprovedLimit: Double,
    monthlyIncome: Double?,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onBack: () -> Unit,
    onOpenRatingDetails: () -> Unit,
    onOpenIncomeEditor: () -> Unit,
    onOpenLoanDetails: (String) -> Unit,
    onQuickPayLoan: (ActiveLoan) -> Unit,
    onOpenCalculator: (LoanType) -> Unit
) {
    val colors = TBankTheme.colors
    val burdenSummary = remember(loans, monthlyIncome) {
        CreditHealthCalculator.calculateDebtBurden(loans, monthlyIncome)
    }
    val offers = remember { buildLoanProductOffers() }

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
                        text = "Кредиты",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Деньги от банка и рейтинг",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            statusBanner?.let { banner ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.green.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = banner,
                                color = colors.green,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = colors.green,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable(onClick = onDismissBanner)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CreditRatingHubCard(
                        score = creditScore,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenRatingDetails
                    )
                    DebtBurdenHubCard(
                        summary = burdenSummary,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenIncomeEditor
                    )
                }
            }

            item {
                Text(
                    text = "Мои обязательства",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }

            if (loans.isEmpty()) {
                item {
                    EmptyObligationsCard()
                }
            } else {
                item {
                    ActiveLoansSummaryCard(loans = loans)
                }
                items(loans, key = { it.id }) { loan ->
                    ActiveLoanCardItem(
                        loan = loan,
                        onClickDetails = { onOpenLoanDetails(loan.id) },
                        onClickPay = { onQuickPayLoan(loan) }
                    )
                }
            }

            item {
                Text(
                    text = "Деньги от банка",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                PreApprovedHeroBanner(
                    preApprovedLimit = preApprovedLimit,
                    onClickApply = { onOpenCalculator(LoanType.CASH) }
                )
            }

            items(offers) { offer ->
                LoanOfferCard(
                    offer = offer,
                    onClick = { onOpenCalculator(offer.type) }
                )
            }
        }
    }
}

@Composable
private fun EmptyObligationsCard() {
    val colors = TBankTheme.colors
    val bkiCategories = remember {
        listOf(
            Triple("Кредиты наличными", Icons.Rounded.Payments, "0"),
            Triple("Кредитные карты", Icons.Rounded.CreditCard, "0"),
            Triple("Ипотека и автокредиты", Icons.Rounded.Home, "0"),
            Triple("Просрочки по БКИ", Icons.Rounded.VerifiedUser, "Нет")
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colors.green.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.green,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "Активных кредитов нет",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Данные обновлены по бюро кредитных историй",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }

            HorizontalDivider(color = colors.divider)

            bkiCategories.forEachIndexed { idx, (label, icon, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = value,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (value == "Нет") colors.green else colors.textSecondary
                    )
                }
                if (idx < bkiCategories.lastIndex) {
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
private fun ActiveLoansSummaryCard(loans: List<ActiveLoan>) {
    val colors = TBankTheme.colors
    val totalRemaining = loans.sumOf { it.remainingPrincipal }
    val totalOriginal = loans.sumOf { it.originalAmount }.coerceAtLeast(1.0)
    val paidFraction = ((totalOriginal - totalRemaining) / totalOriginal).toFloat().coerceIn(0f, 1f)
    val totalMonthly = loans.sumOf { it.monthlyPayment }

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
                        text = "Остаток основного долга",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatRubles(totalRemaining),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.blue.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Активных: ${loans.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.blue
                    )
                }
            }

            LinearProgressIndicator(
                progress = { paidFraction },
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
                    text = "Погашено ${(paidFraction * 100).roundToInt()}%",
                    fontSize = 12.sp,
                    color = colors.green,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Платёж в месяц: ${formatRubles(totalMonthly)}",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ActiveLoanCardItem(
    loan: ActiveLoan,
    onClickDetails: () -> Unit,
    onClickPay: () -> Unit
) {
    val colors = TBankTheme.colors
    val progress = ((loan.originalAmount - loan.remainingPrincipal) / loan.originalAmount.coerceAtLeast(1.0))
        .toFloat()
        .coerceIn(0f, 1f)
    val nextDate = LoanCalculator.formatPaymentDate(loan.paymentDayOfMonth, loan.nextPaymentMonthIndex)
    val nextInstallment = LoanCalculator.buildActiveLoanSchedule(loan).firstOrNull()?.totalPayment
        ?: loan.monthlyPayment

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClickDetails),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colors.yellow.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = loanTypeIcon(loan.type),
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = loan.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Договор •• ${loan.contractNumber.takeLast(4)}",
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceElevated)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${formatRate(loan.annualRatePercent)}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = formatRubles(loan.remainingPrincipal),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = colors.blue,
                    trackColor = colors.surfaceElevated
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Оплачено ${loan.paidMonths} из ${loan.totalTermMonths} мес.",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "из ${formatRubles(loan.originalAmount)}",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ближайший платёж $nextDate",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Text(
                        text = formatRubles(nextInstallment),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                Text(
                    text = "График →",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.blue
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onClickPay,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.yellow,
                        contentColor = Color(0xFF1C1C1E)
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Text(
                        text = "Внести платёж",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = onClickDetails,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Подробнее",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PreApprovedHeroBanner(
    preApprovedLimit: Double,
    onClickApply: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF282A30), Color(0xFF131418))
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFDD2D))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Персональное предложение",
                    color = Color(0xFF1C1C1E),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Вам одобрено до ${formatRubles(preApprovedLimit)}",
                color = Color.White,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Деньги придут на карту Black сразу после подтверждения в приложении",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Button(
                onClick = onClickApply,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFDD2D),
                    contentColor = Color(0xFF1C1C1E)
                )
            ) {
                Text(
                    text = "Рассчитать условия",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LoanOfferCard(
    offer: LoanProductOffer,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(offer.accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = offer.icon,
                    contentDescription = null,
                    tint = offer.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = offer.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.surfaceElevated)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = offer.badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary
                        )
                    }
                }
                Text(
                    text = offer.subtitle,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = offer.rateLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.blue
                    )
                    Text(
                        text = offer.limitLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

private fun buildLoanProductOffers(): List<LoanProductOffer> {
    return listOf(
        LoanProductOffer(
            type = LoanType.CASH,
            title = "Кредит наличными",
            subtitle = "На любые цели без справок и поручителей",
            rateLabel = "от 17,9%",
            limitLabel = "до 5 000 000 ₽",
            badgeText = "Решение за 2 мин",
            icon = Icons.Rounded.Payments,
            accentColor = Color(0xFF126DF7)
        ),
        LoanProductOffer(
            type = LoanType.CAR,
            title = "Автокредит",
            subtitle = "На новый или подержанный автомобиль без КАСКО",
            rateLabel = "от 14,5%",
            limitLabel = "до 8 000 000 ₽",
            badgeText = "Сниженная ставка",
            icon = Icons.Rounded.DirectionsCar,
            accentColor = Color(0xFF00B92D)
        ),
        LoanProductOffer(
            type = LoanType.REFINANCE,
            title = "Рефинансирование",
            subtitle = "Объедините кредиты других банков в один платёж",
            rateLabel = "от 15,9%",
            limitLabel = "до 5 000 000 ₽",
            badgeText = "Выгода на платеже",
            icon = Icons.Rounded.Autorenew,
            accentColor = Color(0xFFFF9500)
        ),
        LoanProductOffer(
            type = LoanType.MORTGAGE,
            title = "Ипотека",
            subtitle = "Новостройки, вторичное жильё и загородные дома",
            rateLabel = "от 12,9%",
            limitLabel = "до 15 000 000 ₽",
            badgeText = "До 20 лет",
            icon = Icons.Rounded.Home,
            accentColor = Color(0xFF9B51E0)
        )
    )
}

internal fun loanTypeIcon(type: LoanType): ImageVector {
    return when (type) {
        LoanType.CASH -> Icons.Rounded.Payments
        LoanType.CAR -> Icons.Rounded.DirectionsCar
        LoanType.REFINANCE -> Icons.Rounded.Autorenew
        LoanType.MORTGAGE -> Icons.Rounded.Home
    }
}

internal fun formatRate(rate: Double): String {
    return String.format(Locale("ru", "RU"), "%.1f", rate)
}

internal fun formatTermLabel(months: Int): String {
    val years = months / LoanCalculator.MONTHS_IN_YEAR
    val remMonths = months % LoanCalculator.MONTHS_IN_YEAR
    return when {
        years == 0 -> "$months мес."
        remMonths == 0 -> "$years г."
        else -> "$years г. $remMonths мес."
    }
}
