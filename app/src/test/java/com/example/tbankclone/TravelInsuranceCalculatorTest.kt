package com.example.tbankclone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TravelInsuranceCalculatorTest {

    @Test
    fun basePriceScalesLinearlyWithTripDaysAndRegion() {
        val russia7 = TravelInsuranceCalculator.calculatePolicyPrice(
            region = TravelRegion.RUSSIA,
            days = 7,
            includeActiveSport = false,
            includeBaggageProtection = false
        )
        val schengen7 = TravelInsuranceCalculator.calculatePolicyPrice(
            region = TravelRegion.SCHENGEN,
            days = 7,
            includeActiveSport = false,
            includeBaggageProtection = false
        )

        assertEquals(805.0, russia7, 0.01)
        assertEquals(1610.0, schengen7, 0.01)
        assertTrue(schengen7 > russia7)
    }

    @Test
    fun activeSportAndBaggageAddonsIncreasePolicyCost() {
        val base = TravelInsuranceCalculator.calculatePolicyPrice(
            region = TravelRegion.WORLDWIDE,
            days = 10,
            includeActiveSport = false,
            includeBaggageProtection = false
        )
        val withAddons = TravelInsuranceCalculator.calculatePolicyPrice(
            region = TravelRegion.WORLDWIDE,
            days = 10,
            includeActiveSport = true,
            includeBaggageProtection = true
        )

        assertEquals(3400.0, base, 0.01)
        assertEquals(5380.0, withAddons, 0.01)
    }

    @Test
    fun clampsOutOfRangeDaysToSupportedBounds() {
        val zeroDays = TravelInsuranceCalculator.calculatePolicyPrice(
            region = TravelRegion.RUSSIA,
            days = 0,
            includeActiveSport = false,
            includeBaggageProtection = false
        )
        val overMax = TravelInsuranceCalculator.calculatePolicyPrice(
            region = TravelRegion.RUSSIA,
            days = 200,
            includeActiveSport = false,
            includeBaggageProtection = false
        )

        assertEquals(TravelRegion.RUSSIA.dailyBaseRubles, zeroDays, 0.01)
        assertEquals(TravelRegion.RUSSIA.dailyBaseRubles * TravelInsuranceCalculator.MAX_TRIP_DAYS, overMax, 0.01)
    }
}
