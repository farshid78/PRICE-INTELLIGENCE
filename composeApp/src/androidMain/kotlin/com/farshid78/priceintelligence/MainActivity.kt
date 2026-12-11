package com.farshid78.priceintelligence

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper
import com.farshid78.priceintelligence.core.database.DatabaseDriverFactory

class MainActivity : ComponentActivity() {
    companion object { var instance: MainActivity? = null }
    override fun onCreate(savedInstanceState: Bundle?) {
        instance = this
        super.onCreate(savedInstanceState)
        val db = AppDatabaseWrapper(DatabaseDriverFactory(this).createDriver())
        setContent {
            App(db)
        }
    }
}