package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.normalization.Normalizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NormalizerTest {
    @Test
    fun normalizeDigitsConvertsPersian() {
        assertEquals("123", Normalizer.normalizeDigits("۱۲۳"))
    }

    @Test
    fun unifyPersianLatinNormalizesVariants() {
        assertEquals("ی ک", Normalizer.unifyPersianLatin("ي ك").trim())
    }

    @Test
    fun cleanTitleRemovesNoise() {
        val r = Normalizer.cleanTitle("  iPhone 15  Pro  NEW  ")
        assertTrue(r.contains("iPhone"))
        assertTrue(!r.contains("NEW"))
    }

    @Test
    fun normalizeCurrencyToRialConvertsToman() {
        assertEquals(1000L, Normalizer.normalizeCurrencyToRial(100L, true))
        assertEquals(100L, Normalizer.normalizeCurrencyToRial(100L, false))
    }

    @Test
    fun extractSpecsFindsStorage() {
        val specs = Normalizer.extractSpecs("گوشی 128GB حافظه")
        assertEquals("128 GB", specs["storage"])
    }

    @Test
    fun normalizeBrandLowercases() {
        assertEquals("samsung", Normalizer.normalizeBrand("Samsung"))
    }
}