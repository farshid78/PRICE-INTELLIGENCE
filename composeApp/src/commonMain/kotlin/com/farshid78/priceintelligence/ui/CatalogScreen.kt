package com.farshid78.priceintelligence.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.farshid78.priceintelligence.core.connectors.SearchResult
import com.farshid78.priceintelligence.core.search.CatalogScanManager
import com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector
import com.farshid78.priceintelligence.openUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel(scope: CoroutineScope? = null) {
    private val _scope = scope ?: CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _results = MutableStateFlow<List<SearchResult>>(emptyList())
    val results: StateFlow<List<SearchResult>> = _results.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun scan(categoryId: String, maxPages: Int = 3) {
        if (categoryId.isBlank()) return
        _loading.value = true
        _error.value = null
        _results.value = emptyList()
        _scope.launch {
            try {
                val manager = CatalogScanManager(DigikalaConnector())
                manager.scanCategories(listOf(categoryId), maxPages).collect { list ->
                    _results.value = list
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "خطا"
            } finally {
                _loading.value = false
            }
        }
    }

    fun close() { _scope.cancel() }
}

@Composable
fun CatalogScreen() {
    val vm = remember { CatalogViewModel() }
    val results by vm.results.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    var categoryId by remember { mutableStateOf("11") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("اسکن دسته‌بندی دیجی‌کالا", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = categoryId,
            onValueChange = { categoryId = it },
            label = { Text("شناسه دسته (مثلاً 11)") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { vm.scan(categoryId) }, enabled = !loading) { Text("اسکن") }
        if (loading) CircularProgressIndicator()
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("یافت‌شده: ${results.size}", style = MaterialTheme.typography.bodyMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results) { r ->
                Column(Modifier.fillMaxWidth().padding(8.dp)) {
                    if (!r.thumbnailUrl.isNullOrBlank()) {
                        RemoteImage(url = r.thumbnailUrl, contentDescription = r.title, modifier = Modifier.fillMaxWidth().height(120.dp))
                    }
                    Text(r.title, style = MaterialTheme.typography.bodyLarge)
                    Text("قیمت: ${r.priceMinor ?: 0}", style = MaterialTheme.typography.bodyMedium)
                    if (r.url.isNotBlank()) {
                        Button(onClick = { openUrl(r.url) }) { Text("باز کردن") }
                    }
                }
            }
        }
    }
}
