package com.farshid78.priceintelligence

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper
import com.farshid78.priceintelligence.core.repository.ProductRepository
import com.farshid78.priceintelligence.core.repository.SqlDelightProductRepository
import com.farshid78.priceintelligence.core.search.ScanResultRepository
import com.farshid78.priceintelligence.core.search.ScanSearchService
import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.connectors.technolife.TechnolifeConnector
import com.farshid78.priceintelligence.theme.PriceIntelligenceTheme
import com.farshid78.priceintelligence.ui.AppShell
import com.farshid78.priceintelligence.ui.LocalDatabase
import com.farshid78.priceintelligence.ui.LocalProductRepository
import com.farshid78.priceintelligence.ui.LocalSearchService
import com.farshid78.priceintelligence.ui.SplashScreen
import kotlinx.coroutines.delay

@Composable
fun App(db: AppDatabaseWrapper) {
    val repository = remember { SqlDelightProductRepository(db) }
    val searchService = remember { ScanSearchService(listOf(DigikalaConnector(), TechnolifeConnector()), ScanResultRepository(db)) }
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(800)
        showSplash = false
    }
    PriceIntelligenceTheme {
        CompositionLocalProvider(LocalProductRepository provides repository) {
            CompositionLocalProvider(LocalDatabase provides db) {
                CompositionLocalProvider(LocalSearchService provides searchService) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                        ) {
                            if (showSplash) SplashScreen() else AppShell()
                        }
                    }
                }
            }
        }
    }
}