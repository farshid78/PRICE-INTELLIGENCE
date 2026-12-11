package com.farshid78.priceintelligence.core.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver

class DatabaseMaintenance(private val driver: SqlDriver) {
    fun integrityCheck(): Boolean {
        return try {
            val result = driver.executeQuery(
                identifier = null,
                sql = "PRAGMA integrity_check",
                parameters = 0,
                mapper = { cursor: app.cash.sqldelight.db.SqlCursor ->
                    QueryResult.Value(
                        if (cursor.next().value) cursor.getString(0) else null,
                    )
                },
            ).value
            result == "ok"
        } catch (e: Exception) {
            false
        }
    }
}