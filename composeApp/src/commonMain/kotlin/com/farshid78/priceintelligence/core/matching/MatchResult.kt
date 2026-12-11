package com.farshid78.priceintelligence.core.matching

data class MatchableProduct(
    val id: Long,
    val brand: String?,
    val title: String,
    val model: String?,
    val mpn: String?,
    val gtin: String?,
    val specs: Map<String, String> = emptyMap(),
)

data class MatchResult(
    val status: MatchStatus,
    val score: Int,
    val reasons: List<String>,
)