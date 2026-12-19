package com.example.tbankclone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private const val BASE_CASHBACK_BONUS = 1327
private const val QUICK_TOP_UP_AMOUNT = 5000.0
private const val TAB_HOME = 0
private const val TAB_PAYMENTS = 1
private const val TAB_CITY = 2
private const val TAB_CHAT = 3
private const val TAB_SHOWCASE = 4

private enum class CreditsLaunchMode {
    HUB,
    CALCULATOR
}

private enum class PaymentsSubScreen {
    CASH_WITHDRAWAL,
    ONLINE_SERVICES,
    CHARITY,
    TRANSPORT,
    MOBILE_TOP_UP,
    GAMES,
    UTILITIES,
    GOSUSLUGI,
    INTERNET_TV,
    REGULAR_PAYMENTS,
    PHONE_TRANSFER_PICKER
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TBankRootApp()
        }
    }
}

@Composable
fun TBankRootApp(viewModel: BankViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var isUnlocked by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(TAB_HOME) }
    var openedCardId by remember { mutableStateOf<String?>(null) }
    var showOperationsScreen by remember { mutableStateOf(false) }
    var creditsLaunchMode by remember { mutableStateOf<CreditsLaunchMode?>(null) }
    var paymentsSubScreen by remember { mutableStateOf<PaymentsSubScreen?>(null) }
    var activePartnerOffer by remember { mutableStateOf<PartnerOfferKind?>(null) }

    val segmentPalette = remember {
        listOf(
            Color(0xFF428BF9),
            Color(0xFFFFB800),
            Color(0xFF00B92D),
            Color(0xFF9B51E0),
            Color(0xFFFF6B35)
        )
    }

    val totalSpent = remember(uiState.transactions) {
        uiState.transactions.filter { !it.isIncome }.sumOf { it.amount }
    }

    val totalCashback = remember(uiState.transactions) {
        uiState.transactions.sumOf { it.cashback }.toInt() + BASE_CASHBACK_BONUS
    }

    val spendingSegments = remember(uiState.transactions, totalSpent) {
        if (totalSpent <= 0.0) {
            listOf(SpendingSegment("Прочее", 1f, Color(0xFF428BF9)))
        } else {
            uiState.transactions
                .filter { !it.isIncome }
                .groupBy { it.category }
                .entries
                .sortedByDescending { entry -> entry.value.sumOf { it.amount } }
                .mapIndexed { idx, (category, list) ->
                    SpendingSegment(
                        category = category,
                        fraction = (list.sumOf { it.amount } / totalSpent).toFloat().coerceAtLeast(0.05f),
                        color = segmentPalette[idx % segmentPalette.size]
                    )
                }
        }
    }

    BackHandler(
        enabled = isUnlocked && (
            activePartnerOffer != null ||
                creditsLaunchMode != null ||
                paymentsSubScreen != null ||
                showOperationsScreen ||
                openedCardId != null ||
                selectedTab != TAB_HOME
            )
    ) {
        when {
            activePartnerOffer != null -> activePartnerOffer = null
            creditsLaunchMode != null -> creditsLaunchMode = null
            paymentsSubScreen != null -> paymentsSubScreen = null
            showOperationsScreen -> showOperationsScreen = false
            openedCardId != null -> openedCardId = null
            selectedTab != TAB_HOME -> selectedTab = TAB_HOME
        }
    }

    TBankTheme(darkTheme = uiState.isDarkTheme) {
        when {
            !isUnlocked -> {
                PinLockScreen(
                    userName = uiState.userName,
                    onUnlock = { isUnlocked = true }
                )
            }
            activePartnerOffer != null -> {
                PartnerOfferHostScreen(
                    kind = activePartnerOffer ?: PartnerOfferKind.TRAVEL_INSURANCE,
                    cards = uiState.cards,
                    onBack = { activePartnerOffer = null },
                    onActivateSubscription = { title, subtitle, amount, iconRes ->
                        viewModel.addRegularPayment(
                            title = title,
                            subtitle = subtitle,
                            amount = amount,
                            dayOfMonth = 19,
                            kind = RegularPaymentKind.SUBSCRIPTION,
                            iconRes = iconRes
                        )
                    },
                    onPayOffer = { cardId, name, category, amount ->
                        viewModel.payService(cardId, name, category, amount)
                    }
                )
            }
            creditsLaunchMode != null -> {
                TBankCreditsScreen(
                    loans = uiState.loans,
                    cards = uiState.cards,
                    creditScore = uiState.creditScore,
                    preApprovedLimit = uiState.preApprovedLimit,
                    monthlyIncome = uiState.monthlyIncome,
                    startInCalculator = creditsLaunchMode == CreditsLaunchMode.CALCULATOR,
                    onBack = { creditsLaunchMode = null },
                    onUpdateMonthlyIncome = { viewModel.updateMonthlyIncome(it) },
                    onPayInstallment = { loanId, cardId ->
                        viewModel.payNextLoanInstallment(loanId, cardId)
                    },
                    onEarlyRepay = { loanId, cardId, amount, strategy ->
                        viewModel.makeEarlyLoanRepayment(loanId, cardId, amount, strategy)
                    },
                    onApplyLoan = { type, amount, term, hasInsurance, cardId ->
                        viewModel.applyForNewLoan(type, amount, term, hasInsurance, cardId)
                    }
                )
            }
            paymentsSubScreen != null -> {
                when (paymentsSubScreen) {
                    PaymentsSubScreen.CASH_WITHDRAWAL -> TBankCashWithdrawalScreen(
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onConfirmWithdrawal = { cardId, amount ->
                            viewModel.payService(cardId, "Снятие наличных QR", "Наличные", amount)
                        }
                    )
                    PaymentsSubScreen.ONLINE_SERVICES -> OnlineServicesScreen(
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPay = { cardId, name, category, amount ->
                            viewModel.payService(cardId, name, category, amount)
                        }
                    )
                    PaymentsSubScreen.CHARITY -> CharityScreen(
                        regionSubtitle = "Московская обл",
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPay = { cardId, name, category, amount ->
                            viewModel.payService(cardId, name, category, amount)
                        }
                    )
                    PaymentsSubScreen.TRANSPORT -> TransportScreen(
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPay = { cardId, name, category, amount ->
                            viewModel.payService(cardId, name, category, amount)
                        }
                    )
                    PaymentsSubScreen.MOBILE_TOP_UP -> MobileTopUpScreen(
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPayMobile = { cardId, title, amount ->
                            viewModel.payService(cardId, title, "Мобильная связь", amount)
                        }
                    )
                    PaymentsSubScreen.GAMES -> GamesPaymentScreen(
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPay = { cardId, name, category, amount ->
                            viewModel.payService(cardId, name, category, amount)
                        }
                    )
                    PaymentsSubScreen.UTILITIES -> UtilitiesScreen(
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPay = { cardId, name, category, amount ->
                            viewModel.payService(cardId, name, category, amount)
                        }
                    )
                    PaymentsSubScreen.GOSUSLUGI -> GosuslugiScreen(
                        regionSubtitle = "Московская обл",
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPay = { cardId, name, category, amount ->
                            viewModel.payService(cardId, name, category, amount)
                        }
                    )
                    PaymentsSubScreen.INTERNET_TV -> InternetTvScreen(
                        regionSubtitle = "Московская обл",
                        cards = uiState.cards,
                        onBack = { paymentsSubScreen = null },
                        onPay = { cardId, name, category, amount ->
                            viewModel.payService(cardId, name, category, amount)
                        }
                    )
                    PaymentsSubScreen.REGULAR_PAYMENTS -> RegularPaymentsScreen(
                        rules = uiState.regularPayments,
                        onBack = { paymentsSubScreen = null },
                        onAddRule = { title, subtitle, amount, day, kind, iconRes ->
                            viewModel.addRegularPayment(title, subtitle, amount, day, kind, iconRes)
                        },
                        onDeleteRule = { ruleId ->
                            viewModel.deleteRegularPayment(ruleId)
                        }
                    )
                    PaymentsSubScreen.PHONE_TRANSFER_PICKER -> PhoneTransferPickerScreen(
                        cards = uiState.cards,
                        onClose = { paymentsSubScreen = null },
                        onTransfer = { cardId, phone, amount ->
                            viewModel.makeTransfer(cardId, phone, amount)
                        }
                    )
                    null -> Unit
                }
            }
            showOperationsScreen -> {
                OperationsAnalyticsScreen(
                    transactions = uiState.transactions,
                    onBack = { showOperationsScreen = false }
                )
            }
            openedCardId != null -> {
                val openedCard = uiState.cards.find { it.id == openedCardId }
                if (openedCard != null) {
                    CardDetailsScreen(
                        card = openedCard,
                        transactions = uiState.transactions.filter { it.cardId == openedCard.id },
                        onBack = { openedCardId = null },
                        onToggleFreeze = { viewModel.toggleCardFreeze(openedCard.id) },
                        onTopUp = { viewModel.topUpCard(openedCard.id, QUICK_TOP_UP_AMOUNT) },
                        onOpenTransfer = {
                            openedCardId = null
                            selectedTab = TAB_PAYMENTS
                        }
                    )
                }
            }
            else -> {
                Scaffold(
                    containerColor = TBankTheme.colors.background,
                    bottomBar = {
                        TBankBottomBar(
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it }
                        )
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (selectedTab) {
                            TAB_HOME -> TBankHomeScreen(
                                userName = uiState.userName,
                                isDarkTheme = uiState.isDarkTheme,
                                totalSpent = totalSpent,
                                totalCashback = totalCashback,
                                spendingSegments = spendingSegments,
                                cards = uiState.cards,
                                transactions = uiState.transactions,
                                loans = uiState.loans,
                                onToggleTheme = { viewModel.toggleTheme() },
                                onCardClick = { openedCardId = it },
                                onTopUpCard = { cardId, amount -> viewModel.topUpCard(cardId, amount) },
                                onOperationsClick = { showOperationsScreen = true },
                                onOpenPayments = { selectedTab = TAB_PAYMENTS },
                                onOpenCity = { selectedTab = TAB_CITY },
                                onOpenCredits = { creditsLaunchMode = CreditsLaunchMode.HUB },
                                onOpenNewProduct = { creditsLaunchMode = CreditsLaunchMode.CALCULATOR }
                            )
                            TAB_PAYMENTS -> TBankPaymentsScreen(
                                cards = uiState.cards,
                                onTransfer = { cardId, phone, amount ->
                                    viewModel.makeTransfer(cardId, phone, amount)
                                },
                                onOpenCredits = { creditsLaunchMode = CreditsLaunchMode.HUB },
                                onOpenCashWithdrawal = { paymentsSubScreen = PaymentsSubScreen.CASH_WITHDRAWAL },
                                onOpenOnlineServices = { paymentsSubScreen = PaymentsSubScreen.ONLINE_SERVICES },
                                onOpenCharity = { paymentsSubScreen = PaymentsSubScreen.CHARITY },
                                onOpenTransport = { paymentsSubScreen = PaymentsSubScreen.TRANSPORT },
                                onOpenMobileTopUp = { paymentsSubScreen = PaymentsSubScreen.MOBILE_TOP_UP },
                                onOpenGames = { paymentsSubScreen = PaymentsSubScreen.GAMES },
                                onOpenUtilities = { paymentsSubScreen = PaymentsSubScreen.UTILITIES },
                                onOpenGosuslugi = { paymentsSubScreen = PaymentsSubScreen.GOSUSLUGI },
                                onOpenInternetTv = { paymentsSubScreen = PaymentsSubScreen.INTERNET_TV },
                                onOpenRegularPayments = { paymentsSubScreen = PaymentsSubScreen.REGULAR_PAYMENTS },
                                onOpenPhoneTransferPicker = { paymentsSubScreen = PaymentsSubScreen.PHONE_TRANSFER_PICKER }
                            )
                            TAB_CITY -> TBankCityScreen(
                                selectedCity = uiState.selectedCity,
                                onSelectCity = { viewModel.updateSelectedCity(it) },
                                onOpenPartnerOffer = { activePartnerOffer = it }
                            )
                            TAB_CHAT -> TBankSupportChatScreen(
                                messages = uiState.chatMessages,
                                tickets = uiState.supportTickets,
                                transactions = uiState.transactions,
                                cards = uiState.cards,
                                isTyping = uiState.isSupportTyping,
                                isOperatorConnected = uiState.isOperatorConnected,
                                onSendMessage = { text, attachment ->
                                    viewModel.sendSupportMessage(text, attachment)
                                },
                                onActionClick = { action ->
                                    when (action.type) {
                                        ChatActionType.OPEN_CREDITS -> creditsLaunchMode = CreditsLaunchMode.HUB
                                        ChatActionType.OPEN_OPERATIONS -> showOperationsScreen = true
                                        ChatActionType.OPEN_CARD_DETAILS -> openedCardId = action.targetId
                                        else -> viewModel.handleSupportStateAction(action)
                                    }
                                },
                                onRateMessage = { id, helpful ->
                                    viewModel.rateSupportMessage(id, helpful)
                                },
                                onRateStars = { id, stars ->
                                    viewModel.rateSupportStars(id, stars)
                                },
                                onCreateTicket = { topic, details ->
                                    viewModel.createSupportTicket(topic, details)
                                },
                                onConnectOperator = { viewModel.connectSupportOperator() },
                                onFreezeCard = { cardId ->
                                    viewModel.handleSupportStateAction(
                                        ChatAction(
                                            id = "call_freeze_$cardId",
                                            label = "Заморозить",
                                            type = ChatActionType.TOGGLE_CARD_FREEZE,
                                            targetId = cardId
                                        )
                                    )
                                }
                            )
                            TAB_SHOWCASE -> TBankMoreScreen(
                                userName = uiState.userName,
                                isDarkTheme = uiState.isDarkTheme,
                                onToggleTheme = { viewModel.toggleTheme() },
                                onOpenOperations = { showOperationsScreen = true },
                                onOpenCredits = { creditsLaunchMode = CreditsLaunchMode.HUB },
                                onOpenPartnerOffer = { activePartnerOffer = it },
                                onLockApp = { isUnlocked = false }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeCreditsWidgetCard(
    loans: List<ActiveLoan>,
    onClick: () -> Unit
) {
    val colors = TBankTheme.colors
    val primaryLoan = loans.firstOrNull()
    val totalDebt = loans.sumOf { it.remainingPrincipal }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF9500).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = Color(0xFFFF9500),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (primaryLoan != null) {
                    val nextDate = LoanCalculator.formatPaymentDate(
                        primaryLoan.paymentDayOfMonth,
                        primaryLoan.nextPaymentMonthIndex
                    )
                    Text(
                        text = formatRubles(totalDebt),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (loans.size == 1) primaryLoan.title else "Кредиты (${loans.size})",
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Платёж ${formatRubles(primaryLoan.monthlyPayment)} • $nextDate",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                } else {
                    Text(
                        text = "Кредиты",
                        fontSize = 18.sp,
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
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
fun TBankAccountCard(card: BankCard, onClick: () -> Unit) {
    val colors = TBankTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(card.iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "₽",
                    color = if (card.iconBgColor == Color(0xFFFFDD2D)) Color(0xFF1C1C1E) else Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatRubles(card.balance),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = card.title,
                        fontSize = 14.sp,
                        color = colors.textSecondary
                    )
                    if (card.isFrozen) {
                        Text(
                            text = "Заморожена",
                            fontSize = 12.sp,
                            color = colors.red,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        card.subtitleBadge?.let { badge ->
                            Text(
                                text = badge,
                                fontSize = 12.sp,
                                color = colors.green,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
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

@Composable
fun TBankBottomBar(selectedTab: Int, onSelectTab: (Int) -> Unit) {
    val colors = TBankTheme.colors
    val labels = listOf("Главная", "Платежи", "Город", "Чат", "Витрина")

    Surface(color = colors.navBar, shadowElevation = 8.dp) {
        NavigationBar(
            containerColor = colors.navBar,
            tonalElevation = 0.dp
        ) {
            labels.forEachIndexed { index, label ->
                val isSelected = selectedTab == index
                val iconTint = if (isSelected) colors.blue else colors.textSecondary
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectTab(index) },
                    icon = {
                        when (index) {
                            TAB_HOME -> TBankNavShieldIcon(tint = iconTint)
                            TAB_PAYMENTS -> TBankNavPaymentsRingIcon(tint = iconTint)
                            TAB_CITY -> TBankNavCityDiamondIcon(tint = iconTint)
                            TAB_CHAT -> Icon(
                                imageVector = Icons.Rounded.ChatBubble,
                                contentDescription = label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                            else -> TBankNavShowcaseGridIcon(tint = iconTint)
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.blue,
                        selectedTextColor = colors.blue,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}
