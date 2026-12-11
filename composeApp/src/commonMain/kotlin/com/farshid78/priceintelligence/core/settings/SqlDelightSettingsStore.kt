package com.farshid78.priceintelligence.core.settings

import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper

class SqlDelightSettingsStore(private val db: AppDatabaseWrapper) : SettingsStore {
    private val q = db.database.priceIntelligenceQueries
    override fun get(key: String): String? = q.getSetting(key).executeAsOneOrNull()
    override fun set(key: String, value: String) { q.upsertSetting(key, value) }
}