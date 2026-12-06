package com.simplemacro.tracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MacrosTest {
    @Test fun partialEntriesAreCombinedWithoutInventingMissingValues() {
        val totals = listOf(
            Entry(Macros(calories = 410.0, protein = 20.0)),
            Entry(Macros(protein = 12.5, fat = 6.0)),
        ).totals()
        assertEquals(Macros(calories = 410.0, protein = 32.5, fat = 6.0), totals)
    }

    @Test fun blankAndZeroAreDifferent() {
        assertTrue(Macros().isEmpty)
        assertFalse(Macros(calories = 0.0).isEmpty)
        assertEquals(Macros(), emptyList<Entry>().totals())
        assertEquals(Macros(carbs = 0.0), listOf(Entry(Macros(carbs = 0.0))).totals())
    }

    @Test fun parsingAcceptsDecimalsAndRejectsInvalidAmounts() {
        assertEquals(12.5, parseAmount("12,5"))
        assertEquals(12.5, parseAmount("12.5"))
        assertEquals(0.0, parseAmount("0"))
        listOf("", "-3", "NaN", "Infinity", "abc", "1000001").forEach {
            assertNull(parseAmount(it))
        }
    }
}
