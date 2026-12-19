package com.example.tbankclone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreditHealthCalculatorTest {

    @Test
    fun ratingZonesMatchFourTierBoundaries() {
        assertEquals(CreditRatingZone.LOW, CreditHealthCalculator.resolveRatingZone(-10))
        assertEquals(CreditRatingZone.LOW, CreditHealthCalculator.resolveRatingZone(1))
        assertEquals(CreditRatingZone.LOW, CreditHealthCalculator.resolveRatingZone(300))
        assertEquals(CreditRatingZone.MEDIUM, CreditHealthCalculator.resolveRatingZone(301))
        assertEquals(CreditRatingZone.MEDIUM, CreditHealthCalculator.resolveRatingZone(600))
        assertEquals(CreditRatingZone.HIGH, CreditHealthCalculator.resolveRatingZone(601))
        assertEquals(CreditRatingZone.HIGH, CreditHealthCalculator.resolveRatingZone(900))
        assertEquals(CreditRatingZone.VERY_HIGH, CreditHealthCalculator.resolveRatingZone(901))
        assertEquals(CreditRatingZone.VERY_HIGH, CreditHealthCalculator.resolveRatingZone(999))
        assertEquals(CreditRatingZone.VERY_HIGH, CreditHealthCalculator.resolveRatingZone(1500))
    }

    @Test
    fun proportionalRatingArcSpansTotalSweepAndMarkerStaysInsideOwnZone() {
        val segments = CreditHealthCalculator.buildRatingArcSegments()
        assertEquals(4, segments.size)

        val endAngle = segments.last().startAngle + segments.last().sweepAngle
        assertEquals(
            CreditHealthCalculator.GAUGE_START_ANGLE + CreditHealthCalculator.GAUGE_SWEEP_ANGLE,
            endAngle,
            0.05f
        )

        val testScores = listOf(1, 150, 300, 301, 450, 600, 601, 785, 900, 901, 950, 999)
        testScores.forEach { score ->
            val zone = CreditHealthCalculator.resolveRatingZone(score)
            val segment = segments.first { it.zone == zone }
            val angle = CreditHealthCalculator.calculateMarkerAngleDegrees(score, segments)
            assertTrue(angle >= segment.startAngle - 0.001f)
            assertTrue(angle <= segment.startAngle + segment.sweepAngle + 0.001f)
        }
    }

    @Test
    fun emptyLoansYieldZeroBurdenEvenWithoutIncome() {
        val summary = CreditHealthCalculator.calculateDebtBurden(emptyList(), null)

        assertEquals(0.0, summary.monthlyDebtPayment, 0.01)
        assertEquals(0, summary.ratioPercent)
        assertEquals(DebtBurdenLevel.NONE, summary.level)
    }

    @Test
    fun activeLoanWithoutIncomeReturnsNullRatio() {
        val loan = sampleLoan(monthlyPayment = 20_000.0)
        val summary = CreditHealthCalculator.calculateDebtBurden(listOf(loan), null)

        assertEquals(20_000.0, summary.monthlyDebtPayment, 0.01)
        assertNull(summary.ratioPercent)
        assertEquals(DebtBurdenLevel.MODERATE, summary.level)
    }

    @Test
    fun debtBurdenClassifiesLowModerateHighAndCriticalLevels() {
        val low = CreditHealthCalculator.calculateDebtBurden(listOf(sampleLoan(30_000.0)), 100_000.0)
        val moderate = CreditHealthCalculator.calculateDebtBurden(listOf(sampleLoan(45_000.0)), 100_000.0)
        val high = CreditHealthCalculator.calculateDebtBurden(listOf(sampleLoan(65_000.0)), 100_000.0)
        val critical = CreditHealthCalculator.calculateDebtBurden(listOf(sampleLoan(90_000.0)), 100_000.0)

        assertEquals(DebtBurdenLevel.LOW, low.level)
        assertEquals(30, low.ratioPercent)
        assertEquals(DebtBurdenLevel.MODERATE, moderate.level)
        assertEquals(DebtBurdenLevel.HIGH, high.level)
        assertEquals(DebtBurdenLevel.CRITICAL, critical.level)
    }

    @Test
    fun ratingFactorsReflectEmptyVersusMultipleLoans() {
        val emptyFactors = CreditHealthCalculator.buildRatingFactors(emptyList(), null)
        val obligationsEmpty = emptyFactors.first { it.title == "Активные обязательства" }
        assertEquals(CreditRatingFactorImpact.POSITIVE, obligationsEmpty.impact)

        val heavyLoans = listOf(sampleLoan(25_000.0), sampleLoan(25_000.0), sampleLoan(25_000.0))
        val heavyFactors = CreditHealthCalculator.buildRatingFactors(heavyLoans, 100_000.0)
        val obligationsHeavy = heavyFactors.first { it.title == "Активные обязательства" }
        val burdenHeavy = heavyFactors.first { it.title == "Долговая нагрузка" }

        assertEquals(CreditRatingFactorImpact.NEGATIVE, obligationsHeavy.impact)
        assertEquals(CreditRatingFactorImpact.NEGATIVE, burdenHeavy.impact)
        assertTrue(burdenHeavy.valueText.contains("75%"))
    }

    private fun sampleLoan(monthlyPayment: Double): ActiveLoan {
        return ActiveLoan(
            id = "loan_${monthlyPayment.toInt()}",
            title = "Кредит наличными",
            type = LoanType.CASH,
            contractNumber = "0001 0002 0003",
            originalAmount = 300_000.0,
            remainingPrincipal = 250_000.0,
            annualRatePercent = 17.9,
            totalTermMonths = 24,
            paidMonths = 4,
            monthlyPayment = monthlyPayment,
            paymentDayOfMonth = 15,
            nextPaymentMonthIndex = 0,
            hasInsurance = true
        )
    }
}
