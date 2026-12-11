package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.normalization.RawRecord
import com.farshid78.priceintelligence.core.normalization.ValidationReason
import com.farshid78.priceintelligence.core.normalization.ValidationResult
import com.farshid78.priceintelligence.core.normalization.Validator
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ValidationTest {

    @BeforeTest
    fun reset() {
        Validator.reset()
    }

    private fun validRaw(seenKeys: Set<String> = emptySet()) = RawRecord(
        title = "Samsung Galaxy A17 128GB 4GB",
        priceMinor = 10000L,
        priceUnit = "IRR",
        url = "https://example.com/p/1",
        source = "digikala",
        sourceId = "1",
        providedSpecs = setOf("brand", "model", "storage", "ram"),
        requiredSpecs = setOf("brand", "model", "storage", "ram"),
        seenKeys = seenKeys,
    )

    @Test
    fun valid() {
        assertEquals(ValidationResult.Valid, Validator.validate(validRaw()))
    }

    @Test
    fun emptyTitle() {
        val r = validRaw().copy(title = "   ")
        assertEquals(ValidationResult.Rejected(ValidationReason.EMPTY_TITLE), Validator.validate(r))
    }

    @Test
    fun invalidPriceNull() {
        val r = validRaw().copy(priceMinor = null)
        assertEquals(ValidationResult.Rejected(ValidationReason.INVALID_PRICE), Validator.validate(r))
    }

    @Test
    fun invalidPriceZero() {
        val r = validRaw().copy(priceMinor = 0L)
        assertEquals(ValidationResult.Rejected(ValidationReason.INVALID_PRICE), Validator.validate(r))
    }

    @Test
    fun invalidPriceNegative() {
        val r = validRaw().copy(priceMinor = -5L)
        assertEquals(ValidationResult.Rejected(ValidationReason.INVALID_PRICE), Validator.validate(r))
    }

    @Test
    fun unknownPriceUnit() {
        val r = validRaw().copy(priceUnit = null)
        assertEquals(ValidationResult.Rejected(ValidationReason.UNKNOWN_PRICE_UNIT), Validator.validate(r))
    }

    @Test
    fun invalidUrlRelative() {
        val r = validRaw().copy(url = "/p/1")
        assertEquals(ValidationResult.Rejected(ValidationReason.INVALID_URL), Validator.validate(r))
    }

    @Test
    fun invalidUrlBlank() {
        val r = validRaw().copy(url = "   ")
        assertEquals(ValidationResult.Rejected(ValidationReason.INVALID_URL), Validator.validate(r))
    }

    @Test
    fun insufficientSpecs() {
        val r = validRaw().copy(providedSpecs = setOf("brand"))
        assertEquals(ValidationResult.Incomplete(ValidationReason.INSUFFICIENT_SPECS), Validator.validate(r))
    }

    @Test
    fun duplicateViaSeenKeys() {
        val r = validRaw(seenKeys = setOf("digikala:1"))
        assertEquals(ValidationResult.Rejected(ValidationReason.DUPLICATE), Validator.validate(r))
    }

    @Test
    fun duplicateViaStateful() {
        Validator.validate(validRaw().copy(sourceId = "99"))
        val dup = validRaw().copy(sourceId = "99")
        assertEquals(ValidationResult.Rejected(ValidationReason.DUPLICATE), Validator.validate(dup))
    }
}