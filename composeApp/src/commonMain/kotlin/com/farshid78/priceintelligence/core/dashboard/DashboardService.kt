package com.farshid78.priceintelligence.core.dashboard

import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper

data class DashboardStats(
    val totalSources: Long,
    val activeSources: Long,
    val operationalSources: Long,
    val validOffers: Long,
    val comparableGroups: Long,
    val lastScanStatus: String?,
    val lastScanTime: Long?,
)

class DashboardService(private val db: AppDatabaseWrapper) {
    private val q = db.database.priceIntelligenceQueries
    fun load(): DashboardStats = DashboardStats(
        totalSources = q.countAllStores().executeAsOne(),
        activeSources = q.countActiveStores().executeAsOne(),
        operationalSources = q.countOperationalStores().executeAsOne(),
        validOffers = q.countOffers().executeAsOne(),
        comparableGroups = q.countComparableGroups().executeAsOne(),
        lastScanStatus = q.getSetting("lastScanStatus").executeAsOneOrNull(),
        lastScanTime = q.getSetting("lastScanTime").executeAsOneOrNull()?.toLongOrNull(),
    )
}