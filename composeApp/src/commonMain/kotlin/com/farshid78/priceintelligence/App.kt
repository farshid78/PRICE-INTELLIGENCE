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
import com.farshid78.priceintelligence.core.domain.Product
import com.farshid78.priceintelligence.core.repository.ProductRepository
import com.farshid78.priceintelligence.core.repository.SqlDelightProductRepository
import com.farshid78.priceintelligence.core.search.DigikalaSearchService
import com.farshid78.priceintelligence.theme.PriceIntelligenceTheme
import com.farshid78.priceintelligence.ui.AppShell
import com.farshid78.priceintelligence.ui.LocalDatabase
import com.farshid78.priceintelligence.ui.LocalProductRepository
import com.farshid78.priceintelligence.ui.LocalSearchService
import com.farshid78.priceintelligence.ui.SplashScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay

@Composable
fun App(db: AppDatabaseWrapper) {
    val repository = remember { SqlDelightProductRepository(db) }
    val searchService = remember { DigikalaSearchService(db, repository) }
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(800)
        showSplash = false
    }
    LaunchedEffect(repository) {
        val existing = repository.observeAll().first()
        if (existing.isEmpty()) {
            val now = 0L
            val samples = listOf(
                Product(0, null, null, "Nokia 105", "https://www.digikala.com", now, now),
            )
            samples.forEach { repository.insert(it) }
        }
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