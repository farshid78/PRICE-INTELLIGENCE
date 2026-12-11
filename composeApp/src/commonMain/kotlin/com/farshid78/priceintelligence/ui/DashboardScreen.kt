package com.farshid78.priceintelligence.ui

import com.farshid78.priceintelligence.core.dashboard.DashboardService
import com.farshid78.priceintelligence.core.dashboard.DashboardStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class DashboardUiState(
    val stats: DashboardStats? = null,
    val message: String? = null,
)

class DashboardViewModel(
    private val service: DashboardService,
    scope: CoroutineScope? = null,
) {
    private val _scope = scope ?: CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _scope.launch {
            try {
                _state.value = DashboardUiState(stats = service.load())
            } catch (e: Exception) {
                _state.value = DashboardUiState(message = e.message)
            }
        }
    }

    fun close() { _scope.cancel() }
}

typealias DashboardState = DashboardViewModel
typealias DashboardController = DashboardViewModel
typealias DashboardPresenter = DashboardViewModel

@Composable
fun DashboardScreen() {
    val db = LocalDatabase.current
    val service = remember { DashboardService(db) }
    val vm = remember { DashboardViewModel(service) }
    val st by vm.state.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Price Intelligence", style = MaterialTheme.typography.titleLarge)
        Text("پلتفرم مقایسه قیمت", style = MaterialTheme.typography.bodyLarge)
        val stats = st.stats
        if (stats == null) {
            Text("در حال بارگذاری…", style = MaterialTheme.typography.bodyLarge)
        } else {
            Text("منابع (کل): ${stats.totalSources}", style = MaterialTheme.typography.bodyLarge)
            Text("منابع (فعال): ${stats.activeSources}", style = MaterialTheme.typography.bodyLarge)
            Text("منابع (عملیاتی): ${stats.operationalSources}", style = MaterialTheme.typography.bodyLarge)
            Text("آگهی معتبر: ${stats.validOffers}", style = MaterialTheme.typography.bodyLarge)
            Text("گروه‌های قابل مقایسه: ${stats.comparableGroups}", style = MaterialTheme.typography.bodyLarge)
            Text("آخرین اسکن: ${stats.lastScanStatus ?: "داده‌ای وجود ندارد"}", style = MaterialTheme.typography.bodyLarge)
            stats.lastScanTime?.let { Text("زمان آخرین اسکن: $it", style = MaterialTheme.typography.bodySmall) }
            if (stats.totalSources == 0L && stats.validOffers == 0L && stats.comparableGroups == 0L) {
                Text("داده‌ای وجود ندارد", style = MaterialTheme.typography.bodyLarge)
            }
        }
        st.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}