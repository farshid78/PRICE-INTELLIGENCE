package com.farshid78.priceintelligence.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun AppShell() {
    var current by remember { mutableStateOf(Screen.Dashboard) }
    var searchQuery by remember { mutableStateOf("") }
    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf(Screen.Dashboard, Screen.Search, Screen.Catalog, Screen.Watchlist, Screen.Alerts, Screen.Settings).forEach { screen ->
                    NavigationBarItem(
                        selected = current == screen,
                        onClick = { current = screen },
                        label = { Text(screen.label) },
                        icon = {},
                    )
                }
            }
        },
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().padding(padding)) {
            when (current) {
                Screen.Splash -> SplashScreen()
                Screen.Dashboard -> DashboardScreen()
                Screen.Search -> SearchScreen { q -> searchQuery = q; current = Screen.SearchResults }
                Screen.SearchResults -> SearchResultsScreen(query = searchQuery)
                Screen.Catalog -> CatalogScreen()
                Screen.PriceHistory -> PriceHistoryScreen()
                Screen.Watchlist -> WatchlistScreen()
                Screen.Alerts -> AlertsScreen()
                Screen.Settings -> SettingsScreen()
                else -> EmptyState("صفحه در دست ساخت")
            }
        }
    }
}