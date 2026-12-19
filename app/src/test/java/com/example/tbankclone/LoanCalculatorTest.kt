package com.example.tbankclone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanCalculatorTest {

    @Test
    fun annuitySchedulePrincipalSumsToOriginalAmount() {
        val principal = 300_000.0
        val rate = 18.0
        val termMonths = 24
        val monthlyPayment = LoanCalculator.calculateMonthlyPayment(principal, rate, termMonths)

        val schedule = LoanCalculator.buildScheduleFromState(
            remainingPrincipal = principal,
            annualRatePercent = rate,
            remainingMonths = termMonths,
            monthlyPayment = monthlyPayment,
            startMonthNumber = 1,
            paymentDayOfMonth = 15,
            startCalendarMonthIndex = 0
        )

        assertEquals(termMonths, schedule.size)
        val totalPrincipalPaid = LoanCalculator.roundMoney(schedule.sumOf { it.principalPart })
        assertEquals(principal, totalPrincipalPaid, 0.05)
        assertEquals(0.0, schedule.last().remainingBalance, 0.01)
    }

    @Test
    fun zeroPercentRateSplitsPrincipalEvenlyWithZeroInterest() {
        val payment = LoanCalculator.calculateMonthlyPayment(120_000.0, 0.0, 12)
        val totalInterest = LoanCalculator.calculateTotalInterest(120_000.0, 0.0, 12)

        assertEquals(10_000.0, payment, 0.01)
        assertEquals(0.0, totalInterest, 0.01)
    }

    @Test
    fun earlyRepaymentReducingTermSavesMoreInterestThanReducingPayment() {
        val loan = ActiveLoan(
            id = "test_loan",
            title = "Кредит наличными",
            type = LoanType.CASH,
            contractNumber = "0001 0002 0003",
            originalAmount = 400_000.0,
            remainingPrincipal = 300_000.0,
            annualRatePercent = 18.0,
            totalTermMonths = 36,
            paidMonths = 12,
            monthlyPayment = LoanCalculator.calculateMonthlyPayment(300_000.0, 18.0, 24),
            paymentDayOfMonth = 20,
            nextPaymentMonthIndex = 0,
            hasInsurance = true
        )

        val reducePayment = LoanCalculator.previewEarlyRepayment(
            loan = loan,
            extraPaymentAmount = 50_000.0,
            strategy = EarlyRepaymentStrategy.REDUCE_PAYMENT
        )
        val reduceTerm = LoanCalculator.previewEarlyRepayment(
            loan = loan,
            extraPaymentAmount = 50_000.0,
            strategy = EarlyRepaymentStrategy.REDUCE_TERM
        )

        assertTrue(reducePayment.newMonthlyPayment < loan.monthlyPayment)
        assertEquals(24, reducePayment.newRemainingMonths)
        assertTrue(reduceTerm.newRemainingMonths < 24)
        assertTrue(reduceTerm.interestSaved > reducePayment.interestSaved)
    }

    @Test
    fun earlyRepaymentCoveringFullDebtClosesLoan() {
        val loan = ActiveLoan(
            id = "test_close",
            title = "Кредит наличными",
            type = LoanType.CASH,
            contractNumber = "0001 0002 0004",
            originalAmount = 100_000.0,
            remainingPrincipal = 40_000.0,
            annualRatePercent = 19.9,
            totalTermMonths = 12,
            paidMonths = 6,
            monthlyPayment = LoanCalculator.calculateMonthlyPayment(40_000.0, 19.9, 6),
            paymentDayOfMonth = 15,
            nextPaymentMonthIndex = 0,
            hasInsurance = false
        )

        val preview = LoanCalculator.previewEarlyRepayment(
            loan = loan,
            extraPaymentAmount = 60_000.0,
            strategy = EarlyRepaymentStrategy.REDUCE_TERM
        )

        assertTrue(preview.closesLoan)
        assertEquals(40_000.0, preview.appliedAmount, 0.01)
        assertEquals(0.0, preview.newRemainingPrincipal, 0.01)
        assertTrue(preview.interestSaved > 0.0)
    }
}
