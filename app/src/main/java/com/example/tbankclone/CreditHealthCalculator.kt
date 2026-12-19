package com.example.tbankclone

import kotlin.math.roundToInt

object CreditHealthCalculator {
    const val MIN_CREDIT_SCORE = 1
    const val MAX_CREDIT_SCORE = 999
    const val GAUGE_START_ANGLE = 150f
    const val GAUGE_SWEEP_ANGLE = 240f
    const val GAUGE_GAP_DEGREES = 11f
    private const val LOW_ZONE_MAX = 300
    private const val MEDIUM_ZONE_MAX = 600
    private const val HIGH_ZONE_MAX = 900
    private const val PERCENT_SCALE = 100.0
    private const val LOW_BURDEN_MAX_PERCENT = 30
    private const val MODERATE_BURDEN_MAX_PERCENT = 50
    private const val HIGH_BURDEN_MAX_PERCENT = 80
    private const val MAX_DISPLAY_BURDEN_PERCENT = 100
    private const val MANY_LOANS_THRESHOLD = 3

    fun clampScore(score: Int): Int {
        return score.coerceIn(MIN_CREDIT_SCORE, MAX_CREDIT_SCORE)
    }

    fun resolveRatingZone(score: Int): CreditRatingZone {
        val clamped = clampScore(score)
        return when {
            clamped <= LOW_ZONE_MAX -> CreditRatingZone.LOW
            clamped <= MEDIUM_ZONE_MAX -> CreditRatingZone.MEDIUM
            clamped <= HIGH_ZONE_MAX -> CreditRatingZone.HIGH
            else -> CreditRatingZone.VERY_HIGH
        }
    }

    fun buildRatingArcSegments(
        startAngle: Float = GAUGE_START_ANGLE,
        totalSweepAngle: Float = GAUGE_SWEEP_ANGLE,
        gapDegrees: Float = GAUGE_GAP_DEGREES
    ): List<RatingArcSegment> {
        val zones = CreditRatingZone.entries
        val totalSpan = zones.sumOf { it.scoreSpan }.toFloat()
        val availableSweep = totalSweepAngle - gapDegrees * (zones.size - 1)
        var cursor = startAngle

        return zones.map { zone ->
            val sweep = availableSweep * (zone.scoreSpan.toFloat() / totalSpan)
            val segment = RatingArcSegment(
                zone = zone,
                startAngle = cursor,
                sweepAngle = sweep
            )
            cursor += sweep + gapDegrees
            segment
        }
    }

    fun calculateMarkerAngleDegrees(
        score: Int,
        segments: List<RatingArcSegment> = buildRatingArcSegments()
    ): Float {
        val clamped = clampScore(score)
        val zone = resolveRatingZone(clamped)
        val segment = segments.first { it.zone == zone }
        val denominator = (zone.maxScore - zone.minScore).coerceAtLeast(1).toFloat()
        val fractionInZone = (clamped - zone.minScore).toFloat() / denominator
        return segment.startAngle + segment.sweepAngle * fractionInZone
    }

    fun calculateDebtBurden(
        loans: List<ActiveLoan>,
        monthlyIncome: Double?
    ): DebtBurdenSummary {
        val monthlyDebtPayment = LoanCalculator.roundMoney(loans.sumOf { it.monthlyPayment })
        if (monthlyDebtPayment <= 0.0) {
            return DebtBurdenSummary(
                monthlyDebtPayment = 0.0,
                monthlyIncome = monthlyIncome,
                ratioPercent = 0,
                level = DebtBurdenLevel.NONE
            )
        }

        if (monthlyIncome == null || monthlyIncome <= 0.0) {
            return DebtBurdenSummary(
                monthlyDebtPayment = monthlyDebtPayment,
                monthlyIncome = null,
                ratioPercent = null,
                level = DebtBurdenLevel.MODERATE
            )
        }

        val rawPercent = ((monthlyDebtPayment / monthlyIncome) * PERCENT_SCALE).roundToInt()
        val displayPercent = rawPercent.coerceIn(1, MAX_DISPLAY_BURDEN_PERCENT)
        val level = when {
            rawPercent <= LOW_BURDEN_MAX_PERCENT -> DebtBurdenLevel.LOW
            rawPercent <= MODERATE_BURDEN_MAX_PERCENT -> DebtBurdenLevel.MODERATE
            rawPercent <= HIGH_BURDEN_MAX_PERCENT -> DebtBurdenLevel.HIGH
            else -> DebtBurdenLevel.CRITICAL
        }

        return DebtBurdenSummary(
            monthlyDebtPayment = monthlyDebtPayment,
            monthlyIncome = monthlyIncome,
            ratioPercent = displayPercent,
            level = level
        )
    }

    fun buildRatingFactors(
        loans: List<ActiveLoan>,
        monthlyIncome: Double?
    ): List<CreditRatingFactor> {
        val burden = calculateDebtBurden(loans, monthlyIncome)
        val activeLoansCount = loans.size

        val burdenFactor = when (burden.level) {
            DebtBurdenLevel.NONE -> CreditRatingFactor(
                title = "Долговая нагрузка",
                valueText = "0%",
                description = "Нет ежемесячных платежей по действующим кредитам",
                impact = CreditRatingFactorImpact.POSITIVE
            )
            DebtBurdenLevel.LOW -> CreditRatingFactor(
                title = "Долговая нагрузка",
                valueText = "${burden.ratioPercent ?: 0}%",
                description = "Платежи находятся в комфортной зоне до 30% от дохода",
                impact = CreditRatingFactorImpact.POSITIVE
            )
            DebtBurdenLevel.MODERATE -> CreditRatingFactor(
                title = "Долговая нагрузка",
                valueText = burden.ratioPercent?.let { "$it%" } ?: "Укажите доход",
                description = if (burden.ratioPercent == null) {
                    "Укажите ежемесячный доход для точной оценки нагрузки"
                } else {
                    "Умеренная нагрузка на ежемесячный бюджет"
                },
                impact = CreditRatingFactorImpact.NEUTRAL
            )
            DebtBurdenLevel.HIGH, DebtBurdenLevel.CRITICAL -> CreditRatingFactor(
                title = "Долговая нагрузка",
                valueText = "${burden.ratioPercent ?: 0}%",
                description = "Высокая доля дохода уходит на обслуживание кредитов",
                impact = CreditRatingFactorImpact.NEGATIVE
            )
        }

        val activeLoansFactor = when {
            activeLoansCount == 0 -> CreditRatingFactor(
                title = "Активные обязательства",
                valueText = "Нет",
                description = "Действующих кредитов, рассрочек и ипотек в БКИ не найдено",
                impact = CreditRatingFactorImpact.POSITIVE
            )
            activeLoansCount < MANY_LOANS_THRESHOLD -> CreditRatingFactor(
                title = "Активные обязательства",
                valueText = "$activeLoansCount",
                description = "Небольшое количество действующих договоров",
                impact = CreditRatingFactorImpact.NEUTRAL
            )
            else -> CreditRatingFactor(
                title = "Активные обязательства",
                valueText = "$activeLoansCount",
                description = "Несколько одновременных кредитов могут снижать рейтинг",
                impact = CreditRatingFactorImpact.NEGATIVE
            )
        }

        return listOf(
            CreditRatingFactor(
                title = "Платёжная дисциплина",
                valueText = "Без просрочек",
                description = "Просроченных платежей в кредитной истории не зафиксировано",
                impact = CreditRatingFactorImpact.POSITIVE
            ),
            burdenFactor,
            activeLoansFactor,
            CreditRatingFactor(
                title = "Запросы в бюро историй",
                valueText = "0 за 30 дней",
                description = "Частые заявки в разные банки временно снижают балл",
                impact = CreditRatingFactorImpact.POSITIVE
            ),
            CreditRatingFactor(
                title = "Возраст кредитной истории",
                valueText = "4 года 2 мес.",
                description = "Чем дольше подтверждённая история, тем выше доверие банков",
                impact = CreditRatingFactorImpact.POSITIVE
            )
        )
    }
}
