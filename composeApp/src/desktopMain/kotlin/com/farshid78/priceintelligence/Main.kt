package com.farshid78.priceintelligence

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper
import com.farshid78.priceintelligence.core.database.DatabaseDriverFactory

fun main() = application {
    val db = AppDatabaseWrapper(DatabaseDriverFactory().createDriver())
    val windowState = rememberWindowState()
    Window(
        onCloseRequest = ::exitApplication,
        title = "Price Intelligence",
        state = windowState,
    ) {
        App(db)
    }
}