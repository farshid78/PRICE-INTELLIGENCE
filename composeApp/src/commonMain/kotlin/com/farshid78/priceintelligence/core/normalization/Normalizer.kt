package com.farshid78.priceintelligence.core.normalization

object Normalizer {

    private val persianToLatinDigits = mapOf(
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
        '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9',
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9',
    )

    fun normalizeDigits(input: String): String =
        input.map { persianToLatinDigits[it] ?: it }.joinToString("")

    fun normalizeWhitespace(input: String): String =
        input.trim().replace(Regex("\\s+"), " ")

    fun unifyPersianLatin(input: String): String {
        var s = input
        // Normalize Arabic/Persian variants
        s = s.replace('ي', 'ی').replace('ك', 'ک').replace('ة', 'ه')
        s = normalizeDigits(s)
        s = normalizeWhitespace(s)
        return s
    }

    fun cleanTitle(title: String): String {
        var s = unifyPersianLatin(title)
        // Remove common noise tokens
        s = s.replace(Regex("(?i)\\b(new|نو|اصل|اورجینال)\\b"), "")
        s = normalizeWhitespace(s)
        return s
    }

    fun normalizeBrand(name: String): String {
        return unifyPersianLatin(name).lowercase().replace(" ", "")
    }

    // Currency: input in Rial or Toman -> output in Rial (minor unit = Rial)
    fun normalizeCurrencyToRial(amount: Long, isToman: Boolean): Long =
        if (isToman) amount * 10 else amount

    fun normalizeUnit(value: String, unit: String): String {
        val v = normalizeDigits(value).trim()
        return "$v $unit"
    }

    fun extractSpecs(title: String): Map<String, String> {
        val specs = mutableMapOf<String, String>()
        val normalized = unifyPersianLatin(title)
        // Capacity like 128GB, 256 GB
        Regex("(\\d+)\\s*(GB|TB|MB)", RegexOption.IGNORE_CASE).findAll(normalized).forEach {
            specs["storage"] = it.groupValues[1] + " " + it.groupValues[2].uppercase()
        }
        // RAM like 8GB RAM
        Regex("(\\d+)\\s*GB\\s*RAM", RegexOption.IGNORE_CASE).findAll(normalized).forEach {
            specs["ram"] = it.groupValues[1] + " GB"
        }
        return specs
    }
}