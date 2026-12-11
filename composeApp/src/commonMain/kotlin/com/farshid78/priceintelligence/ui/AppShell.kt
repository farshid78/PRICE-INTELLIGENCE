package com.farshid78.priceintelligence.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class Screen(val label: String) {
    Dashboard("داشبورد"),
    Catalog("کاتالوگ"),
    Search("جستجو"),
    Settings("تنظیمات"),
}

@Composable
fun AppShell() {
    var current by remember { mutableStateOf(Screen.Dashboard) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (current) {
                Screen.Dashboard -> DashboardScreen()
                Screen.Catalog -> PlaceholderScreen("کاتالوگ")
                Screen.Search -> PlaceholderScreen("جستجو")
                Screen.Settings -> PlaceholderScreen("تنظیمات")
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Price Intelligence",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "پلتفرم مقایسه قیمت (نسخه پایه)",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "پلتفرم: ${platformName()}",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "مسیر داده: ${dataDirectory()}",
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun PlaceholderScreen(label: String) {
    Text(text = label, style = MaterialTheme.typography.titleLarge)
}