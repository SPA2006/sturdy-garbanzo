package com.example.tbankclone

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CashWithdrawalValidatorTest {

    private fun sampleCard(balance: Double = 50_000.0, frozen: Boolean = false): BankCard {
        return BankCard(
            id = "1",
            title = "Black",
            fullNumber = "2200 7007 4192 4829",
            lastFourDigits = "4829",
            expiry = "08/29",
            cvv = "742",
            balance = balance,
            isFrozen = frozen
        )
    }

    @Test
    fun acceptsValidMultipleOfThousandWithinBalance() {
        assertNull(CashWithdrawalValidator.validate(1_000.0, sampleCard()))
        assertNull(CashWithdrawalValidator.validate(15_000.0, sampleCard()))
        assertNull(CashWithdrawalValidator.validate(600_000.0, sampleCard(balance = 700_000.0)))
    }

    @Test
    fun rejectsOutOfBoundsAndNonMultipleAmounts() {
        assertNotNull(CashWithdrawalValidator.validate(null, sampleCard()))
        assertNotNull(CashWithdrawalValidator.validate(500.0, sampleCard()))
        assertNotNull(CashWithdrawalValidator.validate(601_000.0, sampleCard(balance = 700_000.0)))

        val stepErr = CashWithdrawalValidator.validate(2_500.0, sampleCard())
        assertNotNull(stepErr)
        assertTrue(stepErr!!.contains("1000"))
    }

    @Test
    fun rejectsFrozenCardAndInsufficientFunds() {
        assertNotNull(CashWithdrawalValidator.validate(2_000.0, sampleCard(frozen = true)))
        assertNotNull(CashWithdrawalValidator.validate(10_000.0, sampleCard(balance = 5_000.0)))
    }
}
