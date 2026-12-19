package com.example.tbankclone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppContactsCatalogTest {

    @Test
    fun acceptsStandardRussianMobileNumbersForTopUp() {
        assertTrue(AppContactsCatalog.canTopUpBalance("+7 915 350-69-97"))
        assertTrue(AppContactsCatalog.canTopUpBalance("+7 926 962-87-82"))
        assertTrue(AppContactsCatalog.canTopUpBalance("89150453076"))
        assertTrue(AppContactsCatalog.canTopUpBalance("9653388682"))
    }

    @Test
    fun rejectsShortSimAndEmergencyServiceNumbers() {
        assertFalse(AppContactsCatalog.canTopUpBalance("+7 112"))
        assertFalse(AppContactsCatalog.canTopUpBalance("+7 0500"))
        assertFalse(AppContactsCatalog.canTopUpBalance("+7 0590"))
        assertFalse(AppContactsCatalog.canTopUpBalance("+7 100"))
        assertFalse(AppContactsCatalog.canTopUpBalance("+7 1114001"))
    }

    @Test
    fun filtersContactsByNameAndNormalizedPhoneDigits() {
        val byName = AppContactsCatalog.filterContacts("Голубев")
        assertEquals(1, byName.size)
        assertEquals("Евгений Голубев", byName.first().name)

        val byDigits = AppContactsCatalog.filterContacts("9852843032")
        assertEquals(1, byDigits.size)
        assertEquals("Анна Беляева", byDigits.first().name)
    }

    @Test
    fun findsContactsAndGuaranteesUniqueIds() {
        val found = AppContactsCatalog.findByPhone("89857396559")
        assertNotNull(found)
        assertEquals("Станислав Капитонов", found!!.name)

        val ids = AppContactsCatalog.allContacts.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
}
