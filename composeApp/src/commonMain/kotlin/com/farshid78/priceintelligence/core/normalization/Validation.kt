package com.farshid78.priceintelligence.core.normalization

import com.farshid78.priceintelligence.core.connectors.SearchResult

// Reason for rejection/incompleteness. Reasons are an enum, not free text.
enum class ValidationReason {
    EMPTY_TITLE,
    INVALID_PRICE,
    UNKNOWN_PRICE_UNIT,
    INVALID_URL,
    INSUFFICIENT_SPECS,
    DUPLICATE,
}

// Aliases
typealias RejectionReason = ValidationReason
typealias ValidationFailure = ValidationReason
typealias RejectionCause = ValidationReason

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Incomplete(val reason: ValidationReason) : ValidationResult()
    data class Rejected(val reason: ValidationReason) : ValidationResult()
}

// Aliases
typealias ValidationOutcome = ValidationResult

data class RawRecord(
    val title: String? = null,
    val priceMinor: Long? = null,
    val priceUnit: String? = null,
    val url: String? = null,
    val source: String? = null,
    val sourceId: String? = null,
    val specs: Map<String, String> = emptyMap(),
    val providedSpecs: Set<String> = emptySet(),
    val requiredSpecs: Set<String> = emptySet(),
    val seenKeys: Set<String> = emptySet(),
    val duplicateOf: String? = null,
)

// Aliases
typealias RawListing = RawRecord
typealias RawOffer = RawRecord
typealias RawData = RawRecord
typealias ListingRaw = RawRecord

object Validator {

    private val knownUnits = setOf("IRR", "RIAL", "TOMAN", "TOMN", "T")

    // Stateful seen-keys for single-arg validate() calls.
    private val globalSeen = mutableSetOf<String>()

    fun reset() {
        globalSeen.clear()
    }

    fun validate(raw: RawRecord): ValidationResult {
        return validate(raw, raw.seenKeys, useGlobal = raw.seenKeys.isEmpty())
    }

    fun validate(raw: RawRecord, seenKeys: Set<String>): ValidationResult {
        return validate(raw, seenKeys, useGlobal = false)
    }

    private fun validate(raw: RawRecord, seenKeys: Set<String>, useGlobal: Boolean): ValidationResult {
        // 1. EMPTY_TITLE
        if (raw.title.isNullOrBlank()) {
            return ValidationResult.Rejected(ValidationReason.EMPTY_TITLE)
        }
        // 2. INVALID_PRICE
        if (raw.priceMinor == null || raw.priceMinor <= 0L) {
            return ValidationResult.Rejected(ValidationReason.INVALID_PRICE)
        }
        // 3. UNKNOWN_PRICE_UNIT
        val unit = raw.priceUnit?.trim()?.uppercase()
        if (unit.isNullOrBlank() || unit !in knownUnits) {
            return ValidationResult.Rejected(ValidationReason.UNKNOWN_PRICE_UNIT)
        }
        // 4. INVALID_URL
        if (!isValidUrl(raw.url)) {
            return ValidationResult.Rejected(ValidationReason.INVALID_URL)
        }
        // 5. INSUFFICIENT_SPECS -> INCOMPLETE
        if (raw.requiredSpecs.isNotEmpty()) {
            val missing = raw.requiredSpecs - raw.providedSpecs
            if (missing.isNotEmpty()) {
                return ValidationResult.Incomplete(ValidationReason.INSUFFICIENT_SPECS)
            }
        }
        // 6. DUPLICATE
        val key = dedupKey(raw)
        val effectiveSeen = if (useGlobal) globalSeen else seenKeys
        if (raw.duplicateOf != null) {
            return ValidationResult.Rejected(ValidationReason.DUPLICATE)
        }
        if (key != null && key in effectiveSeen) {
            return ValidationResult.Rejected(ValidationReason.DUPLICATE)
        }

        // Success: record key in global set when using global mode.
        if (useGlobal && key != null) {
            globalSeen.add(key)
        }
        return ValidationResult.Valid
    }

    // Overload for SearchResult (raw connector output).
    fun validate(result: SearchResult): ValidationResult {
        val raw = RawRecord(
            title = result.title,
            priceMinor = result.priceMinor,
            priceUnit = result.currency,
            url = result.url,
        )
        return validate(raw, emptySet())
    }

    fun validate(result: SearchResult, seenKeys: Set<String>): ValidationResult {
        val raw = RawRecord(
            title = result.title,
            priceMinor = result.priceMinor,
            priceUnit = result.currency,
            url = result.url,
        )
        return validate(raw, seenKeys)
    }

    private fun isValidUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val t = url.trim()
        if (t.startsWith("/")) return false // relative without base
        if (!t.startsWith("http://") && !t.startsWith("https://")) return false
        if (!t.contains("://")) return false
        if (t.length < 8) return false
        return true
    }

    private fun dedupKey(raw: RawRecord): String? {
        val source = raw.source?.trim()
        val sourceId = raw.sourceId?.trim()
        if (!source.isNullOrBlank() && !sourceId.isNullOrBlank()) {
            return "$source:$sourceId"
        }
        val url = raw.url?.trim()
        if (!url.isNullOrBlank()) return url
        return null
    }
}

// Aliases for the validator object.
object Validation {
    fun validate(raw: RawRecord): ValidationResult = Validator.validate(raw)
    fun validate(raw: RawRecord, seenKeys: Set<String>): ValidationResult = Validator.validate(raw, seenKeys)
    fun validate(result: SearchResult): ValidationResult = Validator.validate(result)
    fun validate(result: SearchResult, seenKeys: Set<String>): ValidationResult = Validator.validate(result, seenKeys)
    fun reset() = Validator.reset()
}

object ValidationEngine {
    fun validate(raw: RawRecord): ValidationResult = Validator.validate(raw)
    fun validate(raw: RawRecord, seenKeys: Set<String>): ValidationResult = Validator.validate(raw, seenKeys)
    fun validate(result: SearchResult): ValidationResult = Validator.validate(result)
    fun validate(result: SearchResult, seenKeys: Set<String>): ValidationResult = Validator.validate(result, seenKeys)
    fun reset() = Validator.reset()
}