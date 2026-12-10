package com.farshid78.priceintelligence.core.intelligence

import com.farshid78.priceintelligence.core.search.SearchQuery

data class ParsedFilters(
    val text: String,
    val maxPriceMinor: Long? = null,
    val minPriceMinor: Long? = null,
    val brand: String? = null,
    val categoryHint: String? = null,
    val attributes: Map<String, String> = emptyMap(),
)

object SmartSearchParser {

    private val persianNumberWords = mapOf(
        "یک" to 1.0, "دو" to 2.0, "سه" to 3.0, "چهار" to 4.0, "پنج" to 5.0,
        "شش" to 6.0, "هفت" to 7.0, "هشت" to 8.0, "نه" to 9.0, "ده" to 10.0,
    )

    private val pricePatterns = listOf(
        Regex("زیر\\s*(\\d+|یک|دو|سه|چهار|پنج|شش|هفت|هشت|نه|ده)\\s*(میلیون|هزار)\\s*تومان"),
        Regex("زیر\\s*(\\d+(?:\\.\\d+)?)\\s*میلیون"),
    )

    private val brands = listOf("نوکیا", "سامسونگ", "اپل", "شیائومی", "هواوی", "Nokia", "Samsung", "Apple", "Xiaomi", "Huawei")

    fun parse(input: String): ParsedFilters {
        var text = input
        var maxPrice: Long? = null

        // Price extraction
        for (p in pricePatterns) {
            val m = p.find(input)
            if (m != null) {
                val rawNum = m.groupValues[1]
                val num = rawNum.toDoubleOrNull() ?: persianNumberWords[rawNum] ?: 0.0
                val unit = m.groupValues.getOrElse(2) { "" }
                val multiplier = when (unit) {
                    "میلیون" -> 1_000_000L
                    "هزار" -> 1_000L
                    else -> 1_000_000L
                }
                maxPrice = (num * multiplier * 10).toLong() // toman -> rial (×10)
                text = text.replace(m.value, "").trim()
                break
            }
        }

        // Brand extraction
        var brand: String? = null
        for (b in brands) {
            if (input.contains(b, ignoreCase = true)) {
                brand = b
                break
            }
        }

        // Attribute hints
        val attrs = mutableMapOf<String, String>()
        if (input.contains("باتری")) attrs["battery"] = "good"
        if (input.contains("دوربین")) attrs["camera"] = "good"

        return ParsedFilters(
            text = text.ifBlank { input },
            maxPriceMinor = maxPrice,
            brand = brand,
            attributes = attrs,
        )
    }

    fun toSearchQuery(parsed: ParsedFilters): SearchQuery {
        return SearchQuery(
            text = parsed.text,
            brand = parsed.brand,
            maxPrice = parsed.maxPriceMinor,
        )
    }
}