package com.farshid78.priceintelligence.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.farshid78.priceintelligence.dataDirectory
import com.farshid78.priceintelligence.db.AppDatabase
import java.io.File

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        val dbFile = File(dataDirectory(), "price_intelligence.db")
        val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        if (!dbFile.exists() || dbFile.length() == 0L) {
            AppDatabase.Schema.create(driver).value
        }
        return driver
    }
}