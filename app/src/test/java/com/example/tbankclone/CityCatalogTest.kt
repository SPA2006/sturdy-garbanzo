package com.example.tbankclone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CityCatalogTest {

    @Test
    fun eventsReflectSelectedCityName() {
        val events = CityCatalog.eventsForCity("Мытищи")
        assertTrue(events.isNotEmpty())
        assertTrue(events.first().title.contains("Мытищи"))

        val fallback = CityCatalog.eventsForCity("")
        assertTrue(fallback.first().title.contains("Мытищи"))
    }

    @Test
    fun searchReturnsEmptyForBlankQuery() {
        assertTrue(CityCatalog.search("", "Мытищи").isEmpty())
        assertTrue(CityCatalog.search("   ", "Мытищи").isEmpty())
    }

    @Test
    fun searchMatchesProductsStoresEventsAndTravelCaseInsensitively() {
        val tv = CityCatalog.search("телевизор", "Мытищи")
        assertTrue(tv.any { it.title.contains("TCL") })

        val store = CityCatalog.search("пятёрочка", "Мытищи")
        assertTrue(store.any { it.title == "Пятёрочка" })

        val hotel = CityCatalog.search("москв", "Мытищи")
        assertTrue(hotel.any { it.title.contains("Москве") })

        val disco = CityCatalog.search("союз", "Казань")
        assertEquals(1, disco.size)
        assertTrue(disco.first().title.contains("Казань"))
    }
}
