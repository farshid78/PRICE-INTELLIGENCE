package com.farshid78.priceintelligence.core.database

import app.cash.sqldelight.db.SqlDriver
import com.farshid78.priceintelligence.db.AppDatabase

class AppDatabaseWrapper(driver: SqlDriver) {
    val database: AppDatabase = AppDatabase(driver)
}