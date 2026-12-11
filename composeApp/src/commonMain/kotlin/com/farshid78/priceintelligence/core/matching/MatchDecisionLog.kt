package com.farshid78.priceintelligence.core.matching

data class MatchDecision(
    val productIdA: Long,
    val productIdB: Long,
    val decision: MatchStatus,
    val reason: String,
    val decidedBy: String,
    val decidedAt: Long,
)

class MatchDecisionLog {
    private val entries = mutableListOf<MatchDecision>()

    fun record(d: MatchDecision) { entries.add(d) }

    fun find(a: Long, b: Long): MatchDecision? =
        entries.lastOrNull { (it.productIdA == a && it.productIdB == b) || (it.productIdA == b && it.productIdB == a) }

    fun all(): List<MatchDecision> = entries.toList()
}