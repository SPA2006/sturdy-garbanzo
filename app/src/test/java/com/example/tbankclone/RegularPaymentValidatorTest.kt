package com.example.tbankclone

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RegularPaymentValidatorTest {

    @Test
    fun acceptsValidAmountAndDayBoundaries() {
        assertNull(RegularPaymentValidator.validate(600.0, 1))
        assertNull(RegularPaymentValidator.validate(1500.0, 15))
        assertNull(RegularPaymentValidator.validate(5000.0, 28))
    }

    @Test
    fun rejectsInvalidAmountsAndOutOfRangeDays() {
        assertNotNull(RegularPaymentValidator.validate(null, 15))
        assertNotNull(RegularPaymentValidator.validate(0.0, 15))
        assertNotNull(RegularPaymentValidator.validate(-100.0, 15))
        assertNotNull(RegularPaymentValidator.validate(500.0, null))
        assertNotNull(RegularPaymentValidator.validate(500.0, 0))
        assertNotNull(RegularPaymentValidator.validate(500.0, 29))
    }
}
