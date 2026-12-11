package com.farshid78.priceintelligence.core.database

import app.cash.sqldelight.db.SqlDriver

class DatabaseMaintenance(private val driver: SqlDriver) {
    fun integrityCheck(): Boolean {
        return try {
            val cursor = driver.executeQuery(null, "PRAGMA integrity_check", 0)
            cursor.next()
            val result = cursor.getString(0)
            cursor.close()
            result == "ok"
        } catch (e: Exception) {
            false
        }
    }
}