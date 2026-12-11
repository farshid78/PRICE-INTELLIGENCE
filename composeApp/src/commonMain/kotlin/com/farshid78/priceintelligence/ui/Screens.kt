package com.farshid78.priceintelligence.ui

import com.farshid78.priceintelligence.platformName

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Price Intelligence", style = MaterialTheme.typography.titleLarge)
        Text("پلتفرم مقایسه قیمت", style = MaterialTheme.typography.bodyLarge)
        Text("پلتفرم: ${platformName()}", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun SearchScreen(onSearch: (String) -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("جستجو", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("نام کالا، برند، مدل…") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { onSearch(query) }) { Text("جستجو") }
    }
}

@Composable
fun SearchResultsScreen(query: String = "") {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("نتایج: $query", style = MaterialTheme.typography.titleLarge)
        EmptyState("نتیجه‌ای یافت نشد")
    }
}

@Composable
fun CategoriesScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("دسته‌بندی‌ها", style = MaterialTheme.typography.titleLarge)
        EmptyState("دسته‌بندی بارگذاری نشده")
    }
}

@Composable
fun ProductDetailsScreen(productId: Long = 0) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("جزئیات محصول #$productId", style = MaterialTheme.typography.titleLarge)
        EmptyState("محصول یافت نشد")
    }
}

@Composable
fun StoreComparisonScreen(productId: Long = 0) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("مقایسه فروشگاه‌ها", style = MaterialTheme.typography.titleLarge)
        EmptyState("پیشنهادی موجود نیست")
    }
}

@Composable
fun PriceHistoryScreen(productId: Long = 0) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("تاریخچه قیمت", style = MaterialTheme.typography.titleLarge)
        EmptyState("داده‌ای موجود نیست")
    }
}

@Composable
fun DiscountAnalysisScreen(productId: Long = 0) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("تحلیل تخفیف", style = MaterialTheme.typography.titleLarge)
        EmptyState("داده‌ای موجود نیست")
    }
}

@Composable
fun WatchlistScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("فهرست نظارت", style = MaterialTheme.typography.titleLarge)
        EmptyState("کالایی در فهرست نیست")
    }
}

@Composable
fun AlertsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("هشدارها", style = MaterialTheme.typography.titleLarge)
        EmptyState("هشداری موجود نیست")
    }
}

@Composable
fun MonitoringCenterScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("مرکز پایش", style = MaterialTheme.typography.titleLarge)
        EmptyState("وظیفه‌ای در حال اجرا نیست")
    }
}

@Composable
fun ScanJobsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("وظایف اسکن", style = MaterialTheme.typography.titleLarge)
        EmptyState("وظیفه‌ای موجود نیست")
    }
}

@Composable
fun ErrorCenterScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("مرکز خطا", style = MaterialTheme.typography.titleLarge)
        EmptyState("خطایی ثبت نشده")
    }
}

@Composable
fun SellerDetailsScreen(sellerId: Long = 0) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("جزئیات فروشنده #$sellerId", style = MaterialTheme.typography.titleLarge)
        EmptyState("فروشنده یافت نشد")
    }
}

@Composable
fun MarketIntelligenceScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("هوش بازار", style = MaterialTheme.typography.titleLarge)
        EmptyState("داده‌ای موجود نیست")
    }
}

@Composable
fun SmartCartScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("سبد هوشمند", style = MaterialTheme.typography.titleLarge)
        EmptyState("سبد خالی است")
    }
}

@Composable
fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("تنظیمات", style = MaterialTheme.typography.titleLarge)
        Text("پوسته: سیستم", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun BackupRestoreScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("پشتیبان و بازیابی", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {}) { Text("پشتیبان") }
            Button(onClick = {}) { Text("بازیابی") }
        }
    }
}

@Composable
fun AboutScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("درباره", style = MaterialTheme.typography.titleLarge)
        Text("Price Intelligence — مقایسه قیمت فروشگاه‌های ایرانی", style = MaterialTheme.typography.bodyLarge)
    }
}