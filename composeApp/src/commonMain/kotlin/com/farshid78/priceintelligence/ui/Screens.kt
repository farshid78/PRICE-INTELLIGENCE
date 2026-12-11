package com.farshid78.priceintelligence.ui

import com.farshid78.priceintelligence.core.database.AppDatabaseWrapper
import com.farshid78.priceintelligence.core.repository.ProductRepository
import com.farshid78.priceintelligence.openUrl
import com.farshid78.priceintelligence.core.search.DigikalaSearchService
import com.farshid78.priceintelligence.core.search.SearchEngine
import com.farshid78.priceintelligence.core.search.SearchQuery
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

val LocalProductRepository = compositionLocalOf<ProductRepository> { error("ProductRepository not provided") }
val LocalDatabase = compositionLocalOf<AppDatabaseWrapper> { error("Database not provided") }
val LocalSearchService = compositionLocalOf<DigikalaSearchService> { error("SearchService not provided") }

@Composable
fun DashboardScreen() {
    val db = LocalDatabase.current
    val products = remember { db.database.priceIntelligenceQueries.selectAllProducts().executeAsList() }
    val watchlist = remember { db.database.priceIntelligenceQueries.selectAllWatchlist().executeAsList() }
    val alerts = remember { db.database.priceIntelligenceQueries.selectAlertRules().executeAsList() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Price Intelligence", style = MaterialTheme.typography.titleLarge)
        Text("پلتفرم مقایسه قیمت", style = MaterialTheme.typography.bodyLarge)
        Text("پلتفرم: ${platformName()}", style = MaterialTheme.typography.labelMedium)
        Text("محصولات: ${products.size}", style = MaterialTheme.typography.bodyLarge)
        Text("فهرست پایش: ${watchlist.size}", style = MaterialTheme.typography.bodyLarge)
        Text("هشدارها: ${alerts.size}", style = MaterialTheme.typography.bodyLarge)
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
    val service = LocalSearchService.current
    val repository = LocalProductRepository.current
    val db = LocalDatabase.current
    var results by remember { mutableStateOf(emptyList<com.farshid78.priceintelligence.core.search.StoredSearchResult>()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        if (query.isBlank()) return@LaunchedEffect
        loading = true
        message = ""
        try {
            results = service.searchAndStore(query)
            if (results.isEmpty()) message = "نتیجه‌ای یافت نشد"
        } catch (e: Exception) {
            message = e.message ?: "خطا"
        } finally {
            loading = false
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("نتایج: $query", style = MaterialTheme.typography.titleLarge)
        if (loading) Text("در حال جستجو...")
        if (message.isNotBlank()) EmptyState(message)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results) { r ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(r.product.canonicalName, style = MaterialTheme.typography.bodyLarge)
                    Text("قیمت: ${r.priceMinor}", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { openUrl(r.url) }) { Text("باز کردن لینک خرید") }
                        Button(onClick = {
                            db.database.priceIntelligenceQueries.insertWatchlist(productId = r.product.id, createdAt = 0)
                        }) { Text("افزودن به پایش") }
                    }
                }
            }
        }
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
    val db = LocalDatabase.current
    val products = remember { db.database.priceIntelligenceQueries.selectAllProducts().executeAsList() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("تاریخچه قیمت", style = MaterialTheme.typography.titleLarge)
        var hasData by remember { mutableStateOf(false) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            products.forEach { p ->
                val listings = db.database.priceIntelligenceQueries.selectAllListingsForProduct(p.id).executeAsList()
                val history = listings.flatMap { l -> db.database.priceIntelligenceQueries.selectPriceHistory(l.id).executeAsList() }
                if (history.isNotEmpty()) hasData = true
                item {
                    Text(p.canonicalName, style = MaterialTheme.typography.bodyLarge)
                }
                items(history) { h ->
                    Text("  ${h.price} - ${h.observedAt}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (!hasData) EmptyState("داده‌ای موجود نیست")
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
    val db = LocalDatabase.current
    val entries = remember { db.database.priceIntelligenceQueries.selectAllWatchlist().executeAsList() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("فهرست نظارت", style = MaterialTheme.typography.titleLarge)
        if (entries.isEmpty()) EmptyState("کالایی در فهرست نیست")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries) { w ->
                val p = remember(w.productId) { db.database.priceIntelligenceQueries.selectProductById(w.productId).executeAsOneOrNull() }
                Text(p?.canonicalName ?: "محصول #${w.productId}", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun AlertsScreen() {
    val db = LocalDatabase.current
    val products = remember { db.database.priceIntelligenceQueries.selectAllProducts().executeAsList() }
    val rules = remember { mutableStateOf(db.database.priceIntelligenceQueries.selectAlertRules().executeAsList()) }
    val status = remember { mutableStateOf(mapOf<Long, String>()) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("هشدارها", style = MaterialTheme.typography.titleLarge)
        Text("محصولات:", style = MaterialTheme.typography.bodyLarge)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(products) { p ->
                val listings = remember(p.id) { db.database.priceIntelligenceQueries.selectAllListingsForProduct(p.id).executeAsList() }
                val price = remember(listings) { listings.flatMap { l -> db.database.priceIntelligenceQueries.selectPriceHistory(l.id).executeAsList() }.firstOrNull()?.price ?: 0L }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(p.canonicalName, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = {
                        db.database.priceIntelligenceQueries.insertAlertRule(
                            productId = p.id,
                            ruleType = "PRICE_DROP",
                            threshold = if (price > 0) price - 1 else 0,
                            isActive = 1,
                            createdAt = 0,
                        )
                        rules.value = db.database.priceIntelligenceQueries.selectAlertRules().executeAsList()
                    }) { Text("افزودن هشدار") }
                }
            }
        }
        Text("قوانین:", style = MaterialTheme.typography.bodyLarge)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(rules.value) { r ->
                val p = remember(r.productId) { db.database.priceIntelligenceQueries.selectProductById(r.productId).executeAsOneOrNull() }
                val listings = remember(r.productId) { db.database.priceIntelligenceQueries.selectAllListingsForProduct(r.productId).executeAsList() }
                val latest = remember(listings) { listings.flatMap { l -> db.database.priceIntelligenceQueries.selectPriceHistory(l.id).executeAsList() }.firstOrNull()?.price ?: 0L }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${p?.canonicalName ?: r.productId}: آستانه ${r.threshold}", style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = {
                        val msg = if (latest > 0 && latest <= (r.threshold ?: 0L)) "هشدار فعال شد" else "بدون هشدار"
                        status.value = status.value + (r.id to msg)
                    }) { Text("بررسی") }
                    Text(status.value[r.id] ?: "")
                }
            }
        }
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
    val db = LocalDatabase.current
    val q = db.database.priceIntelligenceQueries
    var theme by remember { mutableStateOf(q.getSetting("theme").executeAsOneOrNull() ?: "system") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("تنظیمات", style = MaterialTheme.typography.titleLarge)
        Text("پوسته: $theme", style = MaterialTheme.typography.bodyLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { theme = "system"; q.upsertSetting("theme", theme) }) { Text("سیستم") }
            Button(onClick = { theme = "light"; q.upsertSetting("theme", theme) }) { Text("روشن") }
            Button(onClick = { theme = "dark"; q.upsertSetting("theme", theme) }) { Text("تاریک") }
        }
    }
}

@Composable
fun BackupRestoreScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("پشتیبان و بازیابی", style = MaterialTheme.typography.titleLarge)
        EmptyState("به‌زودی")
    }
}

@Composable
fun AboutScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("درباره", style = MaterialTheme.typography.titleLarge)
        Text("Price Intelligence — مقایسه قیمت فروشگاه‌های ایرانی", style = MaterialTheme.typography.bodyLarge)
    }
}