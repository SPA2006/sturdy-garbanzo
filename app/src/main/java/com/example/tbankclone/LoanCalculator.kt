package com.example.tbankclone

import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round

object LoanCalculator {
    const val MONTHS_IN_YEAR = 12
    const val PERCENT_DIVISOR = 100.0
    const val INSURANCE_RATE_DISCOUNT_PERCENT = 2.0
    const val MIN_ANNUAL_RATE_PERCENT = 4.9
    private const val CENTS_FACTOR = 100.0
    private const val MIN_REMAINING_THRESHOLD = 0.01

    private val MONTH_NAMES_GENITIVE = listOf(
        "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря"
    )

    fun effectiveAnnualRate(baseRatePercent: Double, hasInsurance: Boolean): Double {
        val adjusted = if (hasInsurance) {
            baseRatePercent - INSURANCE_RATE_DISCOUNT_PERCENT
        } else {
            baseRatePercent
        }
        return max(MIN_ANNUAL_RATE_PERCENT, roundMoney(adjusted))
    }

    fun calculateMonthlyPayment(
        principal: Double,
        annualRatePercent: Double,
        termMonths: Int
    ): Double {
        if (principal <= 0.0 || termMonths <= 0) return 0.0
        val monthlyRate = monthlyInterestRate(annualRatePercent)
        if (monthlyRate <= 0.0) {
            return roundMoney(principal / termMonths)
        }
        val growthFactor = (1.0 + monthlyRate).pow(termMonths)
        val annuityFactor = (monthlyRate * growthFactor) / (growthFactor - 1.0)
        return roundMoney(principal * annuityFactor)
    }

    fun calculateTotalInterest(
        principal: Double,
        annualRatePercent: Double,
        termMonths: Int
    ): Double {
        if (principal <= 0.0 || termMonths <= 0) return 0.0
        val schedule = buildScheduleFromState(
            remainingPrincipal = principal,
            annualRatePercent = annualRatePercent,
            remainingMonths = termMonths,
            monthlyPayment = calculateMonthlyPayment(principal, annualRatePercent, termMonths),
            startMonthNumber = 1,
            paymentDayOfMonth = 15,
            startCalendarMonthIndex = 0
        )
        return roundMoney(schedule.sumOf { it.interestPart })
    }

    fun calculateRemainingMonths(
        remainingPrincipal: Double,
        annualRatePercent: Double,
        monthlyPayment: Double,
        fallbackMaxMonths: Int
    ): Int {
        if (remainingPrincipal <= MIN_REMAINING_THRESHOLD) return 0
        if (monthlyPayment <= 0.0) return fallbackMaxMonths
        val monthlyRate = monthlyInterestRate(annualRatePercent)
        if (monthlyRate <= 0.0) {
            return max(1, ceil(remainingPrincipal / monthlyPayment).toInt())
        }
        val minInterestPayment = remainingPrincipal * monthlyRate
        if (monthlyPayment <= minInterestPayment) {
            return fallbackMaxMonths
        }
        val ratio = 1.0 - (remainingPrincipal * monthlyRate) / monthlyPayment
        if (ratio <= 0.0) return fallbackMaxMonths
        val exactMonths = -ln(ratio) / ln(1.0 + monthlyRate)
        return max(1, min(fallbackMaxMonths, ceil(exactMonths).toInt()))
    }

    fun previewEarlyRepayment(
        loan: ActiveLoan,
        extraPaymentAmount: Double,
        strategy: EarlyRepaymentStrategy
    ): EarlyRepaymentPreview {
        val currentRemainingMonths = max(1, loan.totalTermMonths - loan.paidMonths)
        val currentRemainingInterest = simulateRemainingInterest(
            principal = loan.remainingPrincipal,
            annualRatePercent = loan.annualRatePercent,
            monthlyPayment = loan.monthlyPayment,
            maxMonths = currentRemainingMonths
        )
        val applied = min(max(0.0, extraPaymentAmount), loan.remainingPrincipal)
        val newPrincipal = roundMoney(max(0.0, loan.remainingPrincipal - applied))

        if (newPrincipal <= MIN_REMAINING_THRESHOLD) {
            return EarlyRepaymentPreview(
                appliedAmount = roundMoney(applied),
                newRemainingPrincipal = 0.0,
                newMonthlyPayment = 0.0,
                newRemainingMonths = 0,
                interestSaved = roundMoney(currentRemainingInterest),
                closesLoan = true
            )
        }

        val newPayment: Double
        val newRemainingMonths: Int
        when (strategy) {
            EarlyRepaymentStrategy.REDUCE_PAYMENT -> {
                newRemainingMonths = currentRemainingMonths
                newPayment = calculateMonthlyPayment(
                    principal = newPrincipal,
                    annualRatePercent = loan.annualRatePercent,
                    termMonths = newRemainingMonths
                )
            }
            EarlyRepaymentStrategy.REDUCE_TERM -> {
                newPayment = loan.monthlyPayment
                newRemainingMonths = calculateRemainingMonths(
                    remainingPrincipal = newPrincipal,
                    annualRatePercent = loan.annualRatePercent,
                    monthlyPayment = newPayment,
                    fallbackMaxMonths = currentRemainingMonths
                )
            }
        }

        val newRemainingInterest = simulateRemainingInterest(
            principal = newPrincipal,
            annualRatePercent = loan.annualRatePercent,
            monthlyPayment = newPayment,
            maxMonths = newRemainingMonths
        )
        val saved = roundMoney(max(0.0, currentRemainingInterest - newRemainingInterest))

        return EarlyRepaymentPreview(
            appliedAmount = roundMoney(applied),
            newRemainingPrincipal = newPrincipal,
            newMonthlyPayment = newPayment,
            newRemainingMonths = newRemainingMonths,
            interestSaved = saved,
            closesLoan = false
        )
    }

    fun buildActiveLoanSchedule(loan: ActiveLoan): List<LoanScheduleItem> {
        val remainingMonths = max(0, loan.totalTermMonths - loan.paidMonths)
        if (remainingMonths == 0 || loan.remainingPrincipal <= MIN_REMAINING_THRESHOLD) {
            return emptyList()
        }
        return buildScheduleFromState(
            remainingPrincipal = loan.remainingPrincipal,
            annualRatePercent = loan.annualRatePercent,
            remainingMonths = remainingMonths,
            monthlyPayment = loan.monthlyPayment,
            startMonthNumber = loan.paidMonths + 1,
            paymentDayOfMonth = loan.paymentDayOfMonth,
            startCalendarMonthIndex = loan.nextPaymentMonthIndex
        )
    }

    fun buildScheduleFromState(
        remainingPrincipal: Double,
        annualRatePercent: Double,
        remainingMonths: Int,
        monthlyPayment: Double,
        startMonthNumber: Int,
        paymentDayOfMonth: Int,
        startCalendarMonthIndex: Int
    ): List<LoanScheduleItem> {
        if (remainingPrincipal <= MIN_REMAINING_THRESHOLD || remainingMonths <= 0) {
            return emptyList()
        }
        val monthlyRate = monthlyInterestRate(annualRatePercent)
        val items = mutableListOf<LoanScheduleItem>()
        var balance = remainingPrincipal

        for (step in 0 until remainingMonths) {
            if (balance <= MIN_REMAINING_THRESHOLD) break
            val interest = roundMoney(balance * monthlyRate)
            val isLastMonth = step == remainingMonths - 1
            val rawPrincipal = if (isLastMonth) {
                balance
            } else {
                min(balance, max(0.0, roundMoney(monthlyPayment - interest)))
            }
            val principalPart = roundMoney(rawPrincipal)
            val totalPayment = roundMoney(principalPart + interest)
            balance = roundMoney(max(0.0, balance - principalPart))

            val monthName = MONTH_NAMES_GENITIVE[(startCalendarMonthIndex + step) % MONTHS_IN_YEAR]
            val status = if (step == 0) LoanPaymentStatus.UPCOMING else LoanPaymentStatus.FUTURE

            items.add(
                LoanScheduleItem(
                    monthNumber = startMonthNumber + step,
                    dateLabel = "$paymentDayOfMonth $monthName",
                    totalPayment = totalPayment,
                    principalPart = principalPart,
                    interestPart = interest,
                    remainingBalance = balance,
                    status = status
                )
            )
        }
        return items
    }

    fun formatPaymentDate(dayOfMonth: Int, monthIndex: Int): String {
        val safeIndex = ((monthIndex % MONTHS_IN_YEAR) + MONTHS_IN_YEAR) % MONTHS_IN_YEAR
        return "$dayOfMonth ${MONTH_NAMES_GENITIVE[safeIndex]}"
    }

    private fun simulateRemainingInterest(
        principal: Double,
        annualRatePercent: Double,
        monthlyPayment: Double,
        maxMonths: Int
    ): Double {
        val schedule = buildScheduleFromState(
            remainingPrincipal = principal,
            annualRatePercent = annualRatePercent,
            remainingMonths = maxMonths,
            monthlyPayment = monthlyPayment,
            startMonthNumber = 1,
            paymentDayOfMonth = 15,
            startCalendarMonthIndex = 0
        )
        return schedule.sumOf { it.interestPart }
    }

    private fun monthlyInterestRate(annualRatePercent: Double): Double {
        return annualRatePercent / PERCENT_DIVISOR / MONTHS_IN_YEAR
    }

    fun roundMoney(value: Double): Double {
        return round(value * CENTS_FACTOR) / CENTS_FACTOR
    }
}
