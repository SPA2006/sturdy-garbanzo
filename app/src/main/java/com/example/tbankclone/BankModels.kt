package com.example.tbankclone

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class BankCard(
    val id: String,
    val title: String,
    val fullNumber: String,
    val lastFourDigits: String,
    val expiry: String,
    val cvv: String,
    val balance: Double,
    val isDark: Boolean = true,
    val isFrozen: Boolean = false,
    val iconBgColor: Color = Color(0xFF126DF7),
    val subtitleBadge: String? = null
)

data class Transaction(
    val id: String,
    val cardId: String,
    val title: String,
    val category: String,
    val dateGroup: String,
    val amount: Double,
    val cashback: Double = 0.0,
    val isIncome: Boolean = false
)

enum class ChatSender {
    USER,
    ASSISTANT,
    OPERATOR
}

enum class ChatAttachmentKind {
    TRANSACTION,
    CARD,
    DOCUMENT,
    PHOTO
}

data class ChatAttachment(
    val kind: ChatAttachmentKind,
    val title: String,
    val subtitle: String,
    val amountText: String? = null,
    val referenceId: String? = null
)

enum class ChatActionType {
    OPEN_CREDITS,
    OPEN_OPERATIONS,
    OPEN_CARD_DETAILS,
    TOGGLE_CARD_FREEZE,
    CREATE_DISPUTE_TICKET,
    CONNECT_OPERATOR,
    ORDER_CERTIFICATE
}

data class ChatAction(
    val id: String,
    val label: String,
    val type: ChatActionType,
    val targetId: String? = null,
    val payload: String? = null
)

data class ChatMessage(
    val id: String,
    val title: String? = null,
    val text: String,
    val time: String,
    val dateLabel: String = "Сегодня",
    val sender: ChatSender,
    val attachment: ChatAttachment? = null,
    val actions: List<ChatAction> = emptyList(),
    val canRate: Boolean = false,
    val isHelpful: Boolean? = null,
    val isRatingPrompt: Boolean = false,
    val starRating: Int? = null
)

enum class SupportTicketStatus(
    val label: String,
    val color: Color
) {
    IN_PROGRESS("В работе", Color(0xFF126DF7)),
    RESOLVED("Решено", Color(0xFF00B92D))
}

data class SupportTicket(
    val id: String,
    val number: String,
    val topic: String,
    val details: String,
    val dateLabel: String,
    val status: SupportTicketStatus
)

data class SupportFaqItem(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val promptText: String
)

data class SupportReplyPlan(
    val text: String,
    val sender: ChatSender,
    val attachment: ChatAttachment? = null,
    val actions: List<ChatAction> = emptyList(),
    val canRate: Boolean = true,
    val connectOperator: Boolean = false
)

data class SpendingSegment(
    val category: String,
    val fraction: Float,
    val color: Color
)

data class CategorySlice(
    val name: String,
    val amount: Double,
    val fraction: Float,
    val color: Color
)

data class PaymentTileItem(
    val title: String,
    val icon: ImageVector,
    val accentColor: Color
)

enum class LoanType(
    val displayTitle: String,
    val shortLabel: String,
    val baseRatePercent: Double,
    val minAmount: Double,
    val maxAmount: Double,
    val minTermMonths: Int,
    val maxTermMonths: Int
) {
    CASH(
        displayTitle = "Кредит наличными",
        shortLabel = "Наличными",
        baseRatePercent = 19.9,
        minAmount = 50_000.0,
        maxAmount = 5_000_000.0,
        minTermMonths = 6,
        maxTermMonths = 60
    ),
    CAR(
        displayTitle = "Автокредит",
        shortLabel = "Авто",
        baseRatePercent = 16.5,
        minAmount = 200_000.0,
        maxAmount = 8_000_000.0,
        minTermMonths = 12,
        maxTermMonths = 84
    ),
    REFINANCE(
        displayTitle = "Рефинансирование",
        shortLabel = "Рефинанс",
        baseRatePercent = 17.9,
        minAmount = 100_000.0,
        maxAmount = 5_000_000.0,
        minTermMonths = 12,
        maxTermMonths = 60
    ),
    MORTGAGE(
        displayTitle = "Ипотека",
        shortLabel = "Ипотека",
        baseRatePercent = 14.9,
        minAmount = 500_000.0,
        maxAmount = 15_000_000.0,
        minTermMonths = 36,
        maxTermMonths = 240
    )
}

enum class EarlyRepaymentStrategy(val label: String) {
    REDUCE_PAYMENT("Уменьшить платёж"),
    REDUCE_TERM("Уменьшить срок")
}

enum class LoanPaymentStatus {
    PAID,
    UPCOMING,
    FUTURE
}

data class LoanScheduleItem(
    val monthNumber: Int,
    val dateLabel: String,
    val totalPayment: Double,
    val principalPart: Double,
    val interestPart: Double,
    val remainingBalance: Double,
    val status: LoanPaymentStatus
)

data class LoanProductOffer(
    val type: LoanType,
    val title: String,
    val subtitle: String,
    val rateLabel: String,
    val limitLabel: String,
    val badgeText: String,
    val icon: ImageVector,
    val accentColor: Color
)

data class ActiveLoan(
    val id: String,
    val title: String,
    val type: LoanType,
    val contractNumber: String,
    val originalAmount: Double,
    val remainingPrincipal: Double,
    val annualRatePercent: Double,
    val totalTermMonths: Int,
    val paidMonths: Int,
    val monthlyPayment: Double,
    val paymentDayOfMonth: Int,
    val nextPaymentMonthIndex: Int,
    val hasInsurance: Boolean,
    val earlyRepaymentsTotal: Double = 0.0
)

data class EarlyRepaymentPreview(
    val appliedAmount: Double,
    val newRemainingPrincipal: Double,
    val newMonthlyPayment: Double,
    val newRemainingMonths: Int,
    val interestSaved: Double,
    val closesLoan: Boolean
)

enum class CreditRatingZone(
    val label: String,
    val rangeLabel: String,
    val summary: String,
    val minScore: Int,
    val maxScore: Int,
    val color: Color
) {
    LOW(
        label = "Низкий",
        rangeLabel = "1–300",
        summary = "Банки могут отказывать в кредитах или предлагать повышенную ставку",
        minScore = 1,
        maxScore = 300,
        color = Color(0xFFE01F19)
    ),
    MEDIUM(
        label = "Средний",
        rangeLabel = "301–600",
        summary = "Есть шанс на одобрение, но условия зависят от долговой нагрузки",
        minScore = 301,
        maxScore = 600,
        color = Color(0xFFFF9500)
    ),
    HIGH(
        label = "Высокий",
        rangeLabel = "601–900",
        summary = "Высокие шансы на одобрение кредита и выгодную процентную ставку",
        minScore = 601,
        maxScore = 900,
        color = Color(0xFF52C41A)
    ),
    VERY_HIGH(
        label = "Очень высокий",
        rangeLabel = "901–999",
        summary = "Максимальная вероятность одобрения на лучших условиях банка",
        minScore = 901,
        maxScore = 999,
        color = Color(0xFF00B92D)
    );

    val scoreSpan: Int
        get() = maxScore - minScore + 1
}

data class RatingArcSegment(
    val zone: CreditRatingZone,
    val startAngle: Float,
    val sweepAngle: Float
)

enum class CreditRatingFactorImpact {
    POSITIVE,
    NEUTRAL,
    NEGATIVE
}

data class CreditRatingFactor(
    val title: String,
    val valueText: String,
    val description: String,
    val impact: CreditRatingFactorImpact
)

enum class DebtBurdenLevel(
    val label: String,
    val hint: String,
    val color: Color
) {
    NONE(
        label = "Нагрузки нет",
        hint = "Активных платежей по кредитам сейчас нет",
        color = Color(0xFF00B92D)
    ),
    LOW(
        label = "Комфортная",
        hint = "Платежи не превышают 30% ежемесячного дохода",
        color = Color(0xFF52C41A)
    ),
    MODERATE(
        label = "Средняя",
        hint = "Платежи занимают от 31% до 50% ежемесячного дохода",
        color = Color(0xFFFF9500)
    ),
    HIGH(
        label = "Высокая",
        hint = "Нагрузка от 51% до 80% может снизить шанс на новый кредит",
        color = Color(0xFFFF5E3A)
    ),
    CRITICAL(
        label = "Критическая",
        hint = "Платежи превышают 80% дохода — стоит снизить нагрузку",
        color = Color(0xFFE01F19)
    )
}

data class DebtBurdenSummary(
    val monthlyDebtPayment: Double,
    val monthlyIncome: Double?,
    val ratioPercent: Int?,
    val level: DebtBurdenLevel
)

enum class CatalogBadgeIcon {
    BUS,
    UTILITY_BUILDING,
    WIFI
}

data class PaymentCatalogEntry(
    val id: String,
    val name: String,
    val iconRes: Int? = null,
    val badgeColor: Color? = null,
    val badgeIcon: CatalogBadgeIcon = CatalogBadgeIcon.BUS,
    val category: String,
    val defaultAmount: Double
)

data class AppContact(
    val id: String,
    val name: String,
    val shortLabel: String,
    val initials: String,
    val phone: String,
    val useGenericAvatar: Boolean = false,
    val isTBankClient: Boolean = false
)

enum class RegularPaymentKind {
    AUTOPAY,
    AUTO_TOP_UP,
    REMINDER,
    SUBSCRIPTION
}

data class RegularPaymentRule(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Double,
    val dayOfMonth: Int,
    val kind: RegularPaymentKind,
    val iconRes: Int? = null
)

enum class PartnerOfferKind {
    YANDEX_360,
    KASPERSKY,
    START,
    PAKET_X5,
    TRIPSTER,
    TRAVEL_INSURANCE
}
