package com.farshid78.priceintelligence.ui

import com.farshid78.priceintelligence.core.sources.Source
import com.farshid78.priceintelligence.core.sources.SourceService
import com.farshid78.priceintelligence.core.sources.SourceStatus
import com.farshid78.priceintelligence.core.sources.defaultSourceService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

data class SourceUiState(
    val sources: List<Source> = emptyList(),
    val name: String = "",
    val baseUrl: String = "",
    val editingId: Long? = null,
    val message: String? = null,
    val busy: Boolean = false,
)

class SourceViewModel(
    private val service: SourceService,
    scope: CoroutineScope? = null,
) {
    private val _scope = scope ?: CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(SourceUiState(sources = service.list()))
    val state: StateFlow<SourceUiState> = _state.asStateFlow()

    // individual flows
    val sources: MutableStateFlow<List<Source>> = MutableStateFlow(service.list())
    val busy: MutableStateFlow<Boolean> = MutableStateFlow(false)

    private var job: Job? = null

    init {
        refresh()
    }

    private fun refresh() {
        val list = service.list()
        _state.value = _state.value.copy(sources = list)
        sources.value = list
    }

    fun setName(v: String) { _state.value = _state.value.copy(name = v) }
    fun setBaseUrl(v: String) { _state.value = _state.value.copy(baseUrl = v) }

    fun add() {
        val st = _state.value
        if (st.name.isBlank()) { _state.value = st.copy(message = "نام الزامی است"); return }
        service.add(st.name, st.baseUrl)
        _state.value = st.copy(name = "", baseUrl = "", editingId = null, message = null)
        refresh()
    }

    fun startEdit(s: Source) {
        _state.value = _state.value.copy(name = s.name, baseUrl = s.baseUrl, editingId = s.id, message = null)
    }

    fun saveEdit() {
        val st = _state.value
        val id = st.editingId ?: return
        service.update(id, st.name, st.baseUrl)
        _state.value = st.copy(name = "", baseUrl = "", editingId = null, message = null)
        refresh()
    }

    fun cancelEdit() {
        _state.value = _state.value.copy(name = "", baseUrl = "", editingId = null, message = null)
    }

    fun delete(id: Long) {
        service.delete(id)
        refresh()
    }

    fun toggle(id: Long) {
        service.toggle(id)
        refresh()
    }

    fun testConnection(id: Long) {
        job?.cancel()
        _state.value = _state.value.copy(busy = true)
        busy.value = true
        job = _scope.launch {
            try {
                service.testConnection(id)
            } catch (e: Exception) {
                _state.value = _state.value.copy(message = e.message)
            } finally {
                _state.value = _state.value.copy(busy = false)
                busy.value = false
                refresh()
            }
        }
    }

    fun testSearch(id: Long) {
        job?.cancel()
        _state.value = _state.value.copy(busy = true)
        busy.value = true
        job = _scope.launch {
            try {
                service.testSearch(id)
            } catch (e: Exception) {
                _state.value = _state.value.copy(message = e.message)
            } finally {
                _state.value = _state.value.copy(busy = false)
                busy.value = false
                refresh()
            }
        }
    }

    fun close() { _scope.cancel() }
}

typealias SourceState = SourceViewModel
typealias SourceController = SourceViewModel
typealias SourcePresenter = SourceViewModel

@Composable
fun SourcesScreen() {
    val service = remember { defaultSourceService() }
    val vm = remember { SourceViewModel(service) }
    val st by vm.state.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("منابع", style = MaterialTheme.typography.titleLarge)
        // form
        OutlinedTextField(value = st.name, onValueChange = { vm.setName(it) }, label = { Text("نام منبع") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = st.baseUrl, onValueChange = { vm.setBaseUrl(it) }, label = { Text("آدرس (URL)") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (st.editingId == null) {
                Button(onClick = { vm.add() }) { Text("افزودن") }
            } else {
                Button(onClick = { vm.saveEdit() }) { Text("ذخیره") }
                TextButton(onClick = { vm.cancelEdit() }) { Text("انصراف") }
            }
        }
        st.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(st.sources) { s ->
                Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(s.name, style = MaterialTheme.typography.bodyLarge)
                    Text(s.baseUrl, style = MaterialTheme.typography.bodySmall)
                    Text("وضعیت: ${statusLabel(s.status)}", style = MaterialTheme.typography.bodyMedium)
                    Text("فعال: ${if (s.isActive) "بله" else "خیر"}", style = MaterialTheme.typography.bodySmall)
                    s.lastTestResult?.let { Text("آخرین تست: $it (${s.lastTestTime})", style = MaterialTheme.typography.bodySmall) }
                    s.errorMessage?.let { Text("خطا: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Switch(checked = s.isActive, onCheckedChange = { vm.toggle(s.id) })
                        TextButton(onClick = { vm.testConnection(s.id) }) { Text("تست اتصال") }
                        TextButton(onClick = { vm.testSearch(s.id) }) { Text("تست جست‌وجو") }
                        TextButton(onClick = { vm.startEdit(s) }) { Text("ویرایش") }
                        TextButton(onClick = { vm.delete(s.id) }) { Text("حذف") }
                    }
                }
            }
        }
        if (st.busy) Text("در حال انجام...", style = MaterialTheme.typography.bodySmall)
    }
}

private fun statusLabel(s: SourceStatus): String = when (s) {
    SourceStatus.DEFINED -> "تعریف‌شده"
    SourceStatus.NEEDS_CONFIG -> "نیازمند پیکربندی"
    SourceStatus.CONNECTED -> "اتصال موفق"
    SourceStatus.SEARCH_OK -> "جست‌وجوی موفق"
    SourceStatus.ERROR -> "دارای خطا"
    SourceStatus.DISABLED -> "غیرفعال"
}