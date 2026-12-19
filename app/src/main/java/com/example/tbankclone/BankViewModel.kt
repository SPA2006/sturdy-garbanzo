package com.example.tbankclone

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private const val INITIAL_CREDIT_SCORE = 785
private const val INITIAL_PREAPPROVED_LIMIT = 1_500_000.0
private const val NEW_LOAN_DEFAULT_PAYMENT_DAY = 19
private const val NEW_LOAN_FIRST_MONTH_INDEX = 0
private const val CONTRACT_NUMBER_MIN = 1000
private const val CONTRACT_NUMBER_RANGE = 9000
private const val BOT_REPLY_DELAY_MS = 750L
private const val MIN_PHONE_LENGTH = 10
private const val MIN_MONTHLY_INCOME = 1_000.0

data class BankUiState(
    val userName: String = "Сергей",
    val isDarkTheme: Boolean = true,
    val selectedCity: String = "Мытищи",
    val creditScore: Int = INITIAL_CREDIT_SCORE,
    val preApprovedLimit: Double = INITIAL_PREAPPROVED_LIMIT,
    val monthlyIncome: Double? = null,
    val isSupportTyping: Boolean = false,
    val isOperatorConnected: Boolean = false,
    val cards: List<BankCard> = listOf(
        BankCard(
            id = "1",
            title = "Black",
            fullNumber = "2200 7007 4192 4829",
            lastFourDigits = "4829",
            expiry = "08/29",
            cvv = "742",
            balance = 124500.50,
            isDark = true,
            iconBgColor = Color(0xFF126DF7)
        ),
        BankCard(
            id = "2",
            title = "Накопительный счёт",
            fullNumber = "4081 7810 0000 9012",
            lastFourDigits = "9012",
            expiry = "12/30",
            cvv = "318",
            balance = 350000.00,
            isDark = false,
            iconBgColor = Color(0xFF00B92D),
            subtitleBadge = "16% годовых"
        ),
        BankCard(
            id = "3",
            title = "Инвестиции",
            fullNumber = "5536 9138 2201 1042",
            lastFourDigits = "1042",
            expiry = "05/28",
            cvv = "509",
            balance = 89420.00,
            isDark = false,
            iconBgColor = Color(0xFFFFDD2D),
            subtitleBadge = "+4,2% за месяц"
        )
    ),
    val loans: List<ActiveLoan> = emptyList(),
    val transactions: List<Transaction> = listOf(
        Transaction("1", "1", "Пятёрочка", "Супермаркеты", "Сегодня", 1840.0, cashback = 18.0),
        Transaction("2", "1", "Яндекс Go", "Такси", "Сегодня", 620.0, cashback = 31.0),
        Transaction("3", "1", "Пополнение с карты", "Пополнения", "Вчера", 45000.0, isIncome = true),
        Transaction("4", "1", "Вкусно — и точка", "Фастфуд", "Вчера", 890.0, cashback = 44.0),
        Transaction("5", "2", "Начисление процентов", "Проценты", "Вчера", 4620.0, isIncome = true),
        Transaction("6", "3", "Покупка акций", "Брокерский счёт", "16 декабря", 12500.0)
    ),
    val chatMessages: List<ChatMessage> = SupportAssistantEngine.initialMessages(),
    val supportTickets: List<SupportTicket> = SupportAssistantEngine.initialTickets(),
    val regularPayments: List<RegularPaymentRule> = emptyList()
)

class BankViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(BankUiState())
    val uiState: StateFlow<BankUiState> = _uiState.asStateFlow()

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun updateSelectedCity(city: String) {
        if (city.isNotBlank()) {
            _uiState.update { it.copy(selectedCity = city.trim()) }
        }
    }

    fun updateMonthlyIncome(income: Double?): String? {
        if (income != null && income < MIN_MONTHLY_INCOME) {
            return "Укажите доход не менее ${formatRubles(MIN_MONTHLY_INCOME)}"
        }
        _uiState.update { it.copy(monthlyIncome = income?.let(LoanCalculator::roundMoney)) }
        return null
    }

    fun toggleCardFreeze(cardId: String) {
        _uiState.update { state ->
            state.copy(
                cards = state.cards.map { card ->
                    if (card.id == cardId) card.copy(isFrozen = !card.isFrozen) else card
                }
            )
        }
    }

    fun topUpCard(cardId: String, amount: Double) {
        if (amount <= 0.0) return
        _uiState.update { state ->
            val updatedCards = state.cards.map { card ->
                if (card.id == cardId) card.copy(balance = card.balance + amount) else card
            }
            val newTransaction = Transaction(
                id = System.currentTimeMillis().toString(),
                cardId = cardId,
                title = "Пополнение СБП",
                category = "Пополнения",
                dateGroup = "Сегодня",
                amount = amount,
                isIncome = true
            )
            state.copy(
                cards = updatedCards,
                transactions = listOf(newTransaction) + state.transactions
            )
        }
    }

    fun makeTransfer(cardId: String, phone: String, amount: Double): String? {
        val digits = AppContactsCatalog.normalizeDigits(phone)
        if (digits.length < MIN_PHONE_LENGTH) return "Введите корректный номер телефона"
        if (amount <= 0.0) return "Сумма должна быть больше нуля"

        val currentCard = _uiState.value.cards.find { it.id == cardId }
            ?: return "Карта не найдена"

        if (currentCard.isFrozen) return "Карта заморожена"
        if (currentCard.balance < amount) return "Недостаточно средств"

        val matchedContact = AppContactsCatalog.findByPhone(phone)
        val recipientLabel = matchedContact?.name ?: AppContactsCatalog.formatRussianMobile(phone)

        _uiState.update { state ->
            val updatedCards = state.cards.map { card ->
                if (card.id == cardId) card.copy(balance = card.balance - amount) else card
            }
            val newTransaction = Transaction(
                id = System.currentTimeMillis().toString(),
                cardId = cardId,
                title = "Перевод • $recipientLabel",
                category = "Переводы",
                dateGroup = "Сегодня",
                amount = amount,
                isIncome = false
            )
            state.copy(
                cards = updatedCards,
                transactions = listOf(newTransaction) + state.transactions
            )
        }
        return null
    }

    fun payNextLoanInstallment(loanId: String, cardId: String): String? {
        val state = _uiState.value
        val loan = state.loans.find { it.id == loanId } ?: return "Кредит не найден"
        val schedule = LoanCalculator.buildActiveLoanSchedule(loan)
        val nextItem = schedule.firstOrNull() ?: return "Кредит уже полностью погашен"
        val card = state.cards.find { it.id == cardId } ?: return "Счёт списания не найден"

        if (card.isFrozen) return "Выбранная карта заморожена"
        if (card.balance < nextItem.totalPayment) return "Недостаточно средств на выбранном счёте"

        _uiState.update { current ->
            val updatedCards = current.cards.map { item ->
                if (item.id == cardId) {
                    item.copy(balance = LoanCalculator.roundMoney(item.balance - nextItem.totalPayment))
                } else {
                    item
                }
            }
            val updatedLoans = current.loans.mapNotNull { item ->
                if (item.id != loanId) {
                    item
                } else if (nextItem.remainingBalance <= 0.01) {
                    null
                } else {
                    item.copy(
                        remainingPrincipal = nextItem.remainingBalance,
                        paidMonths = min(item.totalTermMonths, item.paidMonths + 1),
                        nextPaymentMonthIndex = (item.nextPaymentMonthIndex + 1) % LoanCalculator.MONTHS_IN_YEAR
                    )
                }
            }
            val newTx = Transaction(
                id = "loan_pay_${System.currentTimeMillis()}",
                cardId = cardId,
                title = "Платёж: ${loan.title}",
                category = "Кредиты",
                dateGroup = "Сегодня",
                amount = nextItem.totalPayment,
                isIncome = false
            )
            current.copy(
                cards = updatedCards,
                loans = updatedLoans,
                transactions = listOf(newTx) + current.transactions
            )
        }
        return null
    }

    fun makeEarlyLoanRepayment(
        loanId: String,
        cardId: String,
        amount: Double,
        strategy: EarlyRepaymentStrategy
    ): String? {
        if (amount <= 0.0) return "Введите сумму досрочного погашения"
        val state = _uiState.value
        val loan = state.loans.find { it.id == loanId } ?: return "Кредит не найден"
        val card = state.cards.find { it.id == cardId } ?: return "Счёт списания не найден"

        val preview = LoanCalculator.previewEarlyRepayment(loan, amount, strategy)
        if (card.isFrozen) return "Выбранная карта заморожена"
        if (card.balance < preview.appliedAmount) return "Недостаточно средств на выбранном счёте"

        _uiState.update { current ->
            val updatedCards = current.cards.map { item ->
                if (item.id == cardId) {
                    item.copy(balance = LoanCalculator.roundMoney(item.balance - preview.appliedAmount))
                } else {
                    item
                }
            }
            val updatedLoans = current.loans.mapNotNull { item ->
                if (item.id != loanId) {
                    item
                } else if (preview.closesLoan) {
                    null
                } else {
                    item.copy(
                        remainingPrincipal = preview.newRemainingPrincipal,
                        monthlyPayment = preview.newMonthlyPayment,
                        totalTermMonths = item.paidMonths + preview.newRemainingMonths,
                        earlyRepaymentsTotal = LoanCalculator.roundMoney(
                            item.earlyRepaymentsTotal + preview.appliedAmount
                        )
                    )
                }
            }
            val newTx = Transaction(
                id = "loan_early_${System.currentTimeMillis()}",
                cardId = cardId,
                title = "Досрочно: ${loan.title}",
                category = "Кредиты",
                dateGroup = "Сегодня",
                amount = preview.appliedAmount,
                isIncome = false
            )
            current.copy(
                cards = updatedCards,
                loans = updatedLoans,
                transactions = listOf(newTx) + current.transactions
            )
        }
        return null
    }

    fun applyForNewLoan(
        type: LoanType,
        amount: Double,
        termMonths: Int,
        hasInsurance: Boolean,
        targetCardId: String
    ): String? {
        if (amount < type.minAmount || amount > type.maxAmount) {
            return "Сумма должна быть от ${formatRubles(type.minAmount)} до ${formatRubles(type.maxAmount)}"
        }
        if (termMonths < type.minTermMonths || termMonths > type.maxTermMonths) {
            return "Срок должен быть от ${type.minTermMonths} до ${type.maxTermMonths} мес."
        }
        val state = _uiState.value
        val targetCard = state.cards.find { it.id == targetCardId }
            ?: return "Выберите счёт для зачисления"
        if (targetCard.isFrozen) return "Нельзя зачислить средства на замороженную карту"

        val effectiveRate = LoanCalculator.effectiveAnnualRate(type.baseRatePercent, hasInsurance)
        val monthlyPayment = LoanCalculator.calculateMonthlyPayment(
            principal = amount,
            annualRatePercent = effectiveRate,
            termMonths = termMonths
        )
        val timestamp = System.currentTimeMillis()
        val tailDigits = CONTRACT_NUMBER_MIN + (timestamp % CONTRACT_NUMBER_RANGE).toInt()
        val newLoan = ActiveLoan(
            id = "loan_$timestamp",
            title = type.displayTitle,
            type = type,
            contractNumber = "0519 4402 $tailDigits",
            originalAmount = LoanCalculator.roundMoney(amount),
            remainingPrincipal = LoanCalculator.roundMoney(amount),
            annualRatePercent = effectiveRate,
            totalTermMonths = termMonths,
            paidMonths = 0,
            monthlyPayment = monthlyPayment,
            paymentDayOfMonth = NEW_LOAN_DEFAULT_PAYMENT_DAY,
            nextPaymentMonthIndex = NEW_LOAN_FIRST_MONTH_INDEX,
            hasInsurance = hasInsurance
        )

        _uiState.update { current ->
            val updatedCards = current.cards.map { item ->
                if (item.id == targetCardId) {
                    item.copy(balance = LoanCalculator.roundMoney(item.balance + amount))
                } else {
                    item
                }
            }
            val newTx = Transaction(
                id = "loan_issue_$timestamp",
                cardId = targetCardId,
                title = "Выдача: ${type.displayTitle}",
                category = "Кредиты",
                dateGroup = "Сегодня",
                amount = LoanCalculator.roundMoney(amount),
                isIncome = true
            )
            val updatedLimit = max(0.0, LoanCalculator.roundMoney(current.preApprovedLimit - amount))
            current.copy(
                cards = updatedCards,
                loans = listOf(newLoan) + current.loans,
                transactions = listOf(newTx) + current.transactions,
                preApprovedLimit = updatedLimit
            )
        }
        return null
    }

    fun sendSupportMessage(text: String, attachment: ChatAttachment? = null) {
        val now = currentTimeLabel()
        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            text = text,
            time = now,
            dateLabel = "Сегодня",
            sender = ChatSender.USER,
            attachment = attachment
        )
        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                isSupportTyping = true
            )
        }

        viewModelScope.launch {
            delay(BOT_REPLY_DELAY_MS)
            val snapshot = _uiState.value
            val plan = SupportAssistantEngine.buildReply(
                userText = text,
                attachment = attachment,
                state = snapshot,
                operatorConnected = snapshot.isOperatorConnected
            )
            val replyMsg = ChatMessage(
                id = "r_${System.currentTimeMillis()}",
                text = plan.text,
                time = currentTimeLabel(),
                dateLabel = "Сегодня",
                sender = plan.sender,
                attachment = plan.attachment,
                actions = plan.actions,
                canRate = plan.canRate
            )
            _uiState.update { current ->
                current.copy(
                    chatMessages = current.chatMessages + replyMsg,
                    isSupportTyping = false,
                    isOperatorConnected = current.isOperatorConnected || plan.connectOperator
                )
            }
        }
    }

    fun payService(
        cardId: String,
        recipientName: String,
        category: String,
        amount: Double
    ): String? {
        if (amount <= 0.0) return "Сумма должна быть больше нуля"
        val currentCard = _uiState.value.cards.find { it.id == cardId }
            ?: return "Счёт списания не найден"
        if (currentCard.isFrozen) return "Карта заморожена"
        if (currentCard.balance < amount) return "Недостаточно средств"

        _uiState.update { state ->
            val updatedCards = state.cards.map { card ->
                if (card.id == cardId) {
                    card.copy(balance = LoanCalculator.roundMoney(card.balance - amount))
                } else {
                    card
                }
            }
            val newTransaction = Transaction(
                id = "srv_${System.currentTimeMillis()}",
                cardId = cardId,
                title = recipientName,
                category = category,
                dateGroup = "Сегодня",
                amount = LoanCalculator.roundMoney(amount),
                isIncome = false
            )
            state.copy(
                cards = updatedCards,
                transactions = listOf(newTransaction) + state.transactions
            )
        }
        return null
    }

    fun rateSupportMessage(messageId: String, helpful: Boolean) {
        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.id == messageId) msg.copy(isHelpful = helpful) else msg
                }
            )
        }
    }

    fun rateSupportStars(messageId: String, stars: Int) {
        val clamped = stars.coerceIn(1, 5)
        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(starRating = clamped, isHelpful = clamped >= 4)
                    } else {
                        msg
                    }
                }
            )
        }
    }

    fun connectSupportOperator() {
        if (_uiState.value.isOperatorConnected) {
            appendSupportSystemMessage(
                text = "Специалист Алина уже в чате. Напишите ваш вопрос — помогу разобраться.",
                sender = ChatSender.OPERATOR,
                canRate = false
            )
            return
        }
        _uiState.update { it.copy(isSupportTyping = true) }
        viewModelScope.launch {
            delay(BOT_REPLY_DELAY_MS)
            _uiState.update { current ->
                val msg = ChatMessage(
                    id = "op_${System.currentTimeMillis()}",
                    text = "Здравствуйте! К диалогу подключилась специалист Алина. Расскажите, чем я могу помочь?",
                    time = currentTimeLabel(),
                    dateLabel = "Сегодня",
                    sender = ChatSender.OPERATOR,
                    canRate = false
                )
                current.copy(
                    chatMessages = current.chatMessages + msg,
                    isSupportTyping = false,
                    isOperatorConnected = true
                )
            }
        }
    }

    fun createSupportTicket(topic: String, details: String): String? {
        val validationError = SupportAssistantEngine.validateTicketInput(topic, details)
        if (validationError != null) return validationError

        val ticket = SupportAssistantEngine.createTicket(topic, details, System.currentTimeMillis())
        _uiState.update { current ->
            val sender = if (current.isOperatorConnected) ChatSender.OPERATOR else ChatSender.ASSISTANT
            val confirmationMsg = ChatMessage(
                id = "t_msg_${System.currentTimeMillis()}",
                text = "Обращение ${ticket.number} по теме «${ticket.topic}» зарегистрировано. Статус можно отслеживать в разделе «Мои обращения» в правом верхнем углу чата.",
                time = currentTimeLabel(),
                dateLabel = "Сегодня",
                sender = sender,
                canRate = true
            )
            current.copy(
                supportTickets = listOf(ticket) + current.supportTickets,
                chatMessages = current.chatMessages + confirmationMsg
            )
        }
        return null
    }

    fun handleSupportStateAction(action: ChatAction) {
        when (action.type) {
            ChatActionType.TOGGLE_CARD_FREEZE -> {
                val cardId = action.targetId ?: return
                toggleCardFreeze(cardId)
                val updated = _uiState.value.cards.find { it.id == cardId } ?: return
                val statusMessage = if (updated.isFrozen) {
                    "Карта ${updated.title} •• ${updated.lastFourDigits} заморожена. Все покупки и снятия остановлены."
                } else {
                    "Карта ${updated.title} •• ${updated.lastFourDigits} разморожена и снова готова к оплате."
                }
                appendSupportSystemMessage(
                    text = statusMessage,
                    sender = if (_uiState.value.isOperatorConnected) ChatSender.OPERATOR else ChatSender.ASSISTANT,
                    canRate = true
                )
            }
            ChatActionType.CREATE_DISPUTE_TICKET -> {
                val topic = action.payload ?: "Обращение в поддержку"
                createSupportTicket(
                    topic = topic,
                    details = "Создано из чата поддержки. Требуется проверка операции специалистом."
                )
            }
            ChatActionType.CONNECT_OPERATOR -> connectSupportOperator()
            ChatActionType.ORDER_CERTIFICATE -> {
                val title = action.payload ?: "Справка по счёту"
                sendSupportMessage(
                    text = "Запрос документа: $title",
                    attachment = ChatAttachment(
                        kind = ChatAttachmentKind.DOCUMENT,
                        title = title,
                        subtitle = "Запрос на формирование PDF"
                    )
                )
            }
            ChatActionType.OPEN_CREDITS,
            ChatActionType.OPEN_OPERATIONS,
            ChatActionType.OPEN_CARD_DETAILS -> Unit
        }
    }

    private fun appendSupportSystemMessage(
        text: String,
        sender: ChatSender,
        canRate: Boolean
    ) {
        _uiState.update { current ->
            val msg = ChatMessage(
                id = "sys_${System.currentTimeMillis()}",
                text = text,
                time = currentTimeLabel(),
                dateLabel = "Сегодня",
                sender = sender,
                canRate = canRate
            )
            current.copy(chatMessages = current.chatMessages + msg)
        }
    }

    private fun currentTimeLabel(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    fun addRegularPayment(
        title: String,
        subtitle: String,
        amount: Double,
        dayOfMonth: Int,
        kind: RegularPaymentKind,
        iconRes: Int?
    ): String? {
        if (amount <= 0.0) return "Сумма должна быть больше нуля"
        val safeDay = dayOfMonth.coerceIn(1, 28)
        val rule = RegularPaymentRule(
            id = "reg_${System.currentTimeMillis()}",
            title = title,
            subtitle = subtitle,
            amount = LoanCalculator.roundMoney(amount),
            dayOfMonth = safeDay,
            kind = kind,
            iconRes = iconRes
        )
        _uiState.update { state ->
            state.copy(regularPayments = listOf(rule) + state.regularPayments)
        }
        return null
    }

    fun deleteRegularPayment(ruleId: String) {
        _uiState.update { state ->
            state.copy(regularPayments = state.regularPayments.filterNot { it.id == ruleId })
        }
    }
}
