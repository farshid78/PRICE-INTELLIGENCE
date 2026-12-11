package com.farshid78.priceintelligence.core.normalization

// Normalized mobile-phone specifications extracted from a raw title.
data class MobileSpecs(
    val storageGb: Int?,
    val ramGb: Int?,
    val modelCode: String?,
    val warranty: String, // "official", "company", "none", "UNKNOWN"
)

object Normalizer {

    private val persianToLatinDigits = mapOf(
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
        '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9',
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9',
    )

    // Common RAM sizes (GB) and storage sizes (GB).
    private val commonRam = setOf(2, 3, 4, 6, 8, 12, 16, 24, 32)
    private val commonStorage = setOf(8, 16, 32, 64, 128, 256, 512, 1024, 2048)

    // Brand alias -> standard name. Only brands present in test data; extend later.
    private val brandAliases = mapOf(
        "samsung" to "Samsung", "سامسونگ" to "Samsung",
        "apple" to "Apple", "اپل" to "Apple",
        "xiaomi" to "Xiaomi", "شیائومی" to "Xiaomi", "شیاومی" to "Xiaomi",
        "huawei" to "Huawei", "هواوی" to "Huawei",
        "nokia" to "Nokia", "نوکیا" to "Nokia",
        "motorola" to "Motorola", "موتورولا" to "Motorola",
        "oppo" to "Oppo", "اوپو" to "Oppo",
        "vivo" to "Vivo", "ویوو" to "Vivo",
        "realme" to "Realme", "ریلمی" to "Realme",
        "oneplus" to "OnePlus", "وان پلاس" to "OnePlus",
        "honor" to "Honor", "آنر" to "Honor",
        "lg" to "LG", "ال جی" to "LG",
        "sony" to "Sony", "سونی" to "Sony",
    )

    fun normalizeDigits(input: String): String =
        input.map { persianToLatinDigits[it] ?: it }.joinToString("")

    fun normalizeWhitespace(input: String): String =
        input.trim().replace(Regex("\\s+"), " ")

    fun unifyPersianLatin(input: String): String {
        var s = input
        s = s.replace('ي', 'ی').replace('ك', 'ک').replace('ة', 'ه')
        s = s.replace("ـ", "") // remove tatweel/kashideh
        // Normalize ZWNJ (half-space) to a regular space for consistent matching
        s = s.replace("\u200C", " ")
        s = normalizeDigits(s)
        s = normalizeWhitespace(s)
        return s
    }

    // Full text normalization: Persian/Arabic digits -> Latin, ي->ی, ك->ک,
    // remove tatweel, unify spaces, lowercase Latin letters.
    fun normalizeText(input: String): String {
        var s = unifyPersianLatin(input)
        s = s.lowercase()
        s = normalizeWhitespace(s)
        return s
    }

    fun cleanTitle(title: String): String {
        var s = unifyPersianLatin(title)
        s = s.replace('ـ', ' ')
        // Remove common noise tokens
        s = s.replace(Regex("(?i)\\b(new|نو|اصل|اورجینال|گوشی موبایل|mobile phone)\\b"), " ")
        s = normalizeWhitespace(s)
        return s
    }

    fun normalizeBrand(name: String): String =
        normalizeText(name).replace(" ", "")

    // Map a raw brand string to its standard name, or null if unknown.
    fun standardBrand(raw: String): String? {
        val key = normalizeText(raw).replace(" ", "")
        // direct
        brandAliases[key]?.let { return it }
        // try substring match (brand may be embedded)
        for ((alias, std) in brandAliases) {
            if (key.contains(alias)) return std
        }
        return null
    }

    fun normalizeCurrencyToRial(amount: Long, isToman: Boolean): Long =
        if (isToman) amount * 10 else amount

    fun normalizeUnit(value: String, unit: String): String {
        val v = normalizeDigits(value).trim()
        return "$v $unit"
    }

    // Warranty type from explicit keywords only.
    private fun detectWarranty(title: String): String {
        val t = normalizeText(title)
        return when {
            t.contains("گارانتی رسمی") || t.contains("official warranty") || t.contains("official") -> "official"
            t.contains("گارانتی شرکتی") || t.contains("company warranty") || t.contains("company") -> "company"
            t.contains("بدون گارانتی") || t.contains("no warranty") || t.contains("بدون گارانتی") -> "none"
            else -> "UNKNOWN"
        }
    }

    // Extract specs. Returns map with keys: storage, ram, model, warranty (when found).
    // Bare numbers without a label/unit are ignored (null/not added).
    fun extractSpecs(title: String): Map<String, String> {
        val specs = mutableMapOf<String, String>()
        val normalized = normalizeText(title)

        // "8/256" or "8 / 256" pattern: only when both are common values.
        Regex("(\\d+)\\s*/\\s*(\\d+)").findAll(normalized).forEach { m ->
            val a = m.groupValues[1].toIntOrNull()
            val b = m.groupValues[2].toIntOrNull()
            if (a != null && b != null && a in commonRam && b in commonStorage) {
                specs["ram"] = "$a GB"
                specs["storage"] = "$b GB"
            }
        }

        // RAM match ranges, so storage extraction skips RAM numbers.
        val ramRanges = mutableListOf<IntRange>()
        Regex("(\\d+)\\s*(GB|گیگ)?\\s*(RAM|رم)", RegexOption.IGNORE_CASE)
            .findAll(normalized).forEach { ramRanges.add(it.range) }
        Regex("(RAM|رم)\\s*(\\d+)", RegexOption.IGNORE_CASE)
            .findAll(normalized).forEach { ramRanges.add(it.range) }

        // Capacity with explicit unit: 128GB, 256 GB, 128 گیگ, 1TB, ...
        Regex("(\\d+)\\s*(GB|TB|MB|گیگابایت|گیگ|ترابایت|مگابایت)", RegexOption.IGNORE_CASE)
            .findAll(normalized).forEach { m ->
                // skip if this match overlaps a RAM phrase
                if (ramRanges.any { r -> m.range.first in r || m.range.last in r }) return@forEach
                val num = m.groupValues[1].toIntOrNull() ?: return@forEach
                val unit = m.groupValues[2].lowercase()
                val gb = when (unit) {
                    "tb", "ترابایت" -> num * 1024
                    "mb", "مگابایت" -> num / 1024
                    else -> num
                }
                if (gb in commonStorage && !specs.containsKey("storage")) {
                    specs["storage"] = "$gb GB"
                }
            }

        // RAM explicit: "8GB RAM", "RAM 8", "رم 8 گیگ", "8 گیگ رم"
        Regex("(\\d+)\\s*(GB|گیگ)?\\s*(RAM|رم)", RegexOption.IGNORE_CASE)
            .findAll(normalized).forEach { m ->
                val num = m.groupValues[1].toIntOrNull()
                if (num != null && num in commonRam && !specs.containsKey("ram")) {
                    specs["ram"] = "$num GB"
                }
            }
        Regex("(RAM|رم)\\s*(\\d+)", RegexOption.IGNORE_CASE)
            .findAll(normalized).forEach { m ->
                val num = m.groupValues[2].toIntOrNull()
                if (num != null && num in commonRam && !specs.containsKey("ram")) {
                    specs["ram"] = "$num GB"
                }
            }

        // Warranty
        val w = detectWarranty(title)
        if (w != "UNKNOWN") specs["warranty"] = w

        // Model code: strip brand, storage/ram numbers, noise; take remaining leading tokens
        val model = extractModelCode(title, normalized)
        if (model != null) specs["model"] = model

        return specs
    }

    private fun extractModelCode(title: String, normalized: String): String? {
        // Remove storage/ram capacity tokens and common noise
        var s = normalized
        // remove capacity tokens like 128GB, 8 GB
        s = s.replace(Regex("\\d+\\s*(GB|TB|MB|گیگابایت|گیگ|ترابایت|مگابایت)", RegexOption.IGNORE_CASE), " ")
        // remove slash patterns
        s = s.replace(Regex("\\d+\\s*/\\s*\\d+"), " ")
        // remove warranty phrases
        s = s.replace(Regex("گارانتی (رسمی|شرکتی|بدون گارانتی)|official warranty|company warranty|no warranty"), " ")
        // remove brand tokens
        for (alias in brandAliases.keys) {
            s = s.replace(alias, " ")
        }
        s = normalizeWhitespace(s)
        // remove leading noise words
        val noise = setOf("گوشی", "موبایل", "phone", "mobile", "smartphone", "جدید", "new")
        val tokens = s.split(" ").filter { it.isNotBlank() && it.lowercase() !in noise }
        if (tokens.isEmpty()) return null
        // take up to 4 leading tokens as model code
        return tokens.take(4).joinToString(" ").trim().ifBlank { null }
    }

    // Structured extraction for mobile phones.
    fun extractMobileSpecs(title: String): MobileSpecs {
        val specs = extractSpecs(title)
        val storage = specs["storage"]?.removeSuffix(" GB")?.toIntOrNull()
        val ram = specs["ram"]?.removeSuffix(" GB")?.toIntOrNull()
        val model = specs["model"]
        val warranty = specs["warranty"] ?: "UNKNOWN"
        return MobileSpecs(storage, ram, model, warranty)
    }
}