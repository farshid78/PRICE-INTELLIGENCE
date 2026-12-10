package com.farshid78.priceintelligence.core.search

object UrlValidator {
    private val searchPatterns = listOf("search", "q=", "query=", "/s?", "catalogsearch")

    fun isProductUrl(url: String): Boolean {
        if (url.isBlank()) return false
        val lower = url.lowercase()
        if (!lower.startsWith("http")) return false
        if (searchPatterns.any { lower.contains(it) }) return false
        // A product URL should contain an id or slug segment
        return lower.contains("/product") || lower.contains("/p/") || lower.contains("/dp/") || lower.contains("/item")
    }
}