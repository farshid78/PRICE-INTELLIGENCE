package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.normalization.MobileSpecs
import com.farshid78.priceintelligence.core.normalization.Normalizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NormalizationTest {

    @Test
    fun normalizeDigitsPersianToLatin() {
        assertEquals("128", Normalizer.normalizeDigits("۱۲۸"))
        assertEquals("4", Normalizer.normalizeDigits("٤"))
    }

    @Test
    fun unifyPersianLatinVariants() {
        assertEquals("ی ک", Normalizer.unifyPersianLatin("ي ك"))
    }

    @Test
    fun normalizeTextLowercasesAndCollapses() {
        val out = Normalizer.normalizeText("  Samsung  GALAXY  ")
        assertEquals("samsung galaxy", out)
    }

    @Test
    fun normalizeTextRemovesTatweel() {
        val out = Normalizer.normalizeText("سـامـسونگ")
        assertEquals("سامسونگ", out)
    }

    @Test
    fun cleanTitleRemovesNoise() {
        val out = Normalizer.cleanTitle("گوشی موبایل سامسونگ Galaxy A17 جدید")
        assertTrue(!out.contains("گوشی"))
        assertTrue(out.contains("samsung") || out.contains("سامسونگ"))
    }

    @Test
    fun standardBrandKnown() {
        assertEquals("Samsung", Normalizer.standardBrand("سامسونگ"))
        assertEquals("Xiaomi", Normalizer.standardBrand("Xiaomi"))
    }

    @Test
    fun standardBrandUnknown() {
        assertNull(Normalizer.standardBrand("UnknownBrandXYZ"))
    }

    @Test
    fun extractSpecsStorageAndRam() {
        val s = Normalizer.extractSpecs("Samsung Galaxy A17 128GB 4GB RAM")
        assertEquals("128 GB", s["storage"])
        assertEquals("4 GB", s["ram"])
    }

    @Test
    fun extractSpecsSlashPattern() {
        val s = Normalizer.extractSpecs("Xiaomi Redmi Note 13 8/256GB")
        assertEquals("8 GB", s["ram"])
        assertEquals("256 GB", s["storage"])
    }

    @Test
    fun bareNumberAloneIsIgnored() {
        val s = Normalizer.extractSpecs("گوشی موبایل 256")
        assertNull(s["storage"])
        assertNull(s["ram"])
    }

    @Test
    fun persianDigitsInSpecs() {
        val s = Normalizer.extractSpecs("گوشی سامسونگ ظرفیت ۱۲۸ گیگابایت رم ۴ گیگ")
        assertEquals("128 GB", s["storage"])
        assertEquals("4 GB", s["ram"])
    }

    @Test
    fun missingRamIsNull() {
        val s = Normalizer.extractSpecs("Apple iPhone 15 128GB")
        assertEquals("128 GB", s["storage"])
        assertNull(s["ram"])
    }

    @Test
    fun twoTitlesSameProductSameSpecs() {
        val a = Normalizer.extractMobileSpecs("گوشی موبایل سامسونگ مدل Galaxy A17 4G دو سیم کارت ظرفیت 128 گیگابایت و رم 4 گیگابایت")
        val b = Normalizer.extractMobileSpecs("Samsung Galaxy A17 4G Dual SIM 128GB 4GB RAM")
        assertEquals(a.storageGb, b.storageGb)
        assertEquals(a.ramGb, b.ramGb)
        assertEquals(a.warranty, b.warranty)
    }

    @Test
    fun twoStorageVersionsDiffer() {
        val a = Normalizer.extractMobileSpecs("Samsung Galaxy A17 128GB 4GB RAM")
        val b = Normalizer.extractMobileSpecs("Samsung Galaxy A17 256GB 4GB RAM")
        assertTrue(a.storageGb != b.storageGb)
    }

    @Test
    fun warrantyOfficial() {
        val s = Normalizer.extractSpecs("Huawei P60 Pro 256GB 8GB RAM گارانتی رسمی")
        assertEquals("official", s["warranty"])
    }

    @Test
    fun warrantyCompany() {
        val s = Normalizer.extractSpecs("Huawei P60 Pro 8/256 گارانتی شرکتی")
        assertEquals("company", s["warranty"])
    }

    @Test
    fun warrantyNone() {
        val s = Normalizer.extractSpecs("Nokia G42 128GB 4GB RAM بدون گارانتی")
        assertEquals("none", s["warranty"])
    }

    @Test
    fun warrantyUnknownWhenAbsent() {
        val ms = Normalizer.extractMobileSpecs("Apple iPhone 15 128GB")
        assertEquals("UNKNOWN", ms.warranty)
    }

    @Test
    fun modelCodeNotNull() {
        val ms = Normalizer.extractMobileSpecs("Samsung Galaxy A17 4G 128GB 4GB RAM")
        assertTrue(ms.modelCode != null)
    }

    @Test
    fun mobileSpecsRamStorage() {
        val ms = Normalizer.extractMobileSpecs("Xiaomi Redmi Note 13 8/256GB")
        assertEquals(8, ms.ramGb)
        assertEquals(256, ms.storageGb)
    }
}