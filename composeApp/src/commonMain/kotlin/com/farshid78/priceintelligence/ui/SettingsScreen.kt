package com.farshid78.priceintelligence.ui

import com.farshid78.priceintelligence.core.settings.AppSettings
import com.farshid78.priceintelligence.core.settings.SettingsService
import com.farshid78.priceintelligence.core.settings.SqlDelightSettingsStore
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class SettingsUiState(
    val maxPagesPerSource: String = "1",
    val requestDelayMs: String = "0",
    val concurrency: String = "1",
    val timeoutMs: String = "30000",
    val priceUnit: String = "IRR",
    val showProbable: Boolean = true,
    val message: String? = null,
)

class SettingsViewModel(
    private val service: SettingsService,
    scope: CoroutineScope? = null,
) {
    private val _scope = scope ?: CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        val s = service.load()
        _state.value = SettingsUiState(
            maxPagesPerSource = s.maxPagesPerSource.toString(),
            requestDelayMs = s.requestDelayMs.toString(),
            concurrency = s.concurrency.toString(),
            timeoutMs = s.timeoutMs.toString(),
            priceUnit = s.priceUnit,
            showProbable = s.showProbable,
        )
    }

    fun setMaxPages(v: String) { _state.value = _state.value.copy(maxPagesPerSource = v) }
    fun setDelay(v: String) { _state.value = _state.value.copy(requestDelayMs = v) }
    fun setConcurrency(v: String) { _state.value = _state.value.copy(concurrency = v) }
    fun setTimeout(v: String) { _state.value = _state.value.copy(timeoutMs = v) }
    fun setPriceUnit(v: String) { _state.value = _state.value.copy(priceUnit = v) }
    fun setShowProbable(v: Boolean) { _state.value = _state.value.copy(showProbable = v) }

    fun save() {
        val st = _state.value
        val s = AppSettings(
            maxPagesPerSource = st.maxPagesPerSource.toIntOrNull() ?: 1,
            requestDelayMs = st.requestDelayMs.toLongOrNull() ?: 0L,
            concurrency = st.concurrency.toIntOrNull() ?: 1,
            timeoutMs = st.timeoutMs.toLongOrNull() ?: 30_000L,
            priceUnit = st.priceUnit,
            showProbable = st.showProbable,
        )
        service.save(s)
        _state.value = st.copy(message = "ذخیره شد")
    }

    fun close() { _scope.cancel() }
}

typealias SettingsState = SettingsViewModel
typealias SettingsController = SettingsViewModel
typealias SettingsPresenter = SettingsViewModel

@Composable
fun SettingsScreen() {
    val db = LocalDatabase.current
    val service = remember { SettingsService(SqlDelightSettingsStore(db)) }
    val vm = remember { SettingsViewModel(service) }
    val st by vm.state.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("تنظیمات", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = st.maxPagesPerSource, onValueChange = { vm.setMaxPages(it) }, label = { Text("حداکثر صفحات هر منبع") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = st.requestDelayMs, onValueChange = { vm.setDelay(it) }, label = { Text("فاصله درخواست (ms)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = st.concurrency, onValueChange = { vm.setConcurrency(it) }, label = { Text("هم‌زمانی") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = st.timeoutMs, onValueChange = { vm.setTimeout(it) }, label = { Text("timeout (ms)") }, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("واحد قیمت: ${st.priceUnit}")
            Button(onClick = { vm.setPriceUnit(if (st.priceUnit == "IRR") "TOMAN" else "IRR") }) { Text("تغییر") }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("نمایش نتایج احتمالی")
            Switch(checked = st.showProbable, onCheckedChange = { vm.setShowProbable(it) })
        }
        Button(onClick = { vm.save() }) { Text("ذخیره") }
        st.message?.let { Text(it) }
    }
}