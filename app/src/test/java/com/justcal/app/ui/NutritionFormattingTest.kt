package com.justcal.app.ui

import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionFormattingTest {
    @Test fun formattingFollowsTheAppLocaleAndPreservesExactRounding() {
        val value = BigDecimal("1234.25")
        assertEquals("1234.3", formatNutrition(value, 1, Locale.ENGLISH))
        assertEquals("1234,3", formatNutrition(value, 1, Locale.forLanguageTag("ru")))
        assertEquals("9007199254740993", formatNutrition(BigDecimal("9007199254740992.5"), 0, Locale.ENGLISH))
        assertEquals("0", formatNutrition(BigDecimal.ZERO, 2, Locale.forLanguageTag("ru")))
    }
    @org.junit.Test fun comparisonUsesExactHundredthsAndLocalizedCompactDisplay() {
        val parse = com.justcal.app.domain.FoodValidator::nutritionHundredths
        assertEquals(parse("183.2"), parse("183,20"))
        assertEquals(parse("11"), parse("11.00"))
        assertEquals(parse("6.4"), parse("6,40"))
        assertEquals(1L, requireNotNull(parse("6.41")) - requireNotNull(parse("6.4")))
        assertEquals(0L, parse("0"))
        for (input in listOf("", "-", "NaN", "6.401", "1e2")) org.junit.Assert.assertNull(parse(input))
        assertEquals("183,2", formatNutrition(BigDecimal("183.20"), 2, Locale.forLanguageTag("ru")))
        assertEquals("183.2", formatNutrition(BigDecimal("183.20"), 2, Locale.ENGLISH))
    }
}
