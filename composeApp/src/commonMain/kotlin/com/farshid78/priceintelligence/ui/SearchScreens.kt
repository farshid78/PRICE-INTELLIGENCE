package com.farshid78.priceintelligence.ui

import androidx.compose.foundation.layout.height
import com.farshid78.priceintelligence.core.search.SearchService
import com.farshid78.priceintelligence.core.search.ScanParams
import com.farshid78.priceintelligence.core.search.ScanResult
import com.farshid78.priceintelligence.core.search.ScanStatus
import com.farshid78.priceintelligence.core.search.SourceReport
import com.farshid78.priceintelligence.core.search.SourceStatus
import com.farshid78.priceintelligence.core.search.defaultSearchService
import com.farshid78.priceintelligence.core.matching.CandidateOffer
import com.farshid78.priceintelligence.core.matching.ComparisonResult
import com.farshid78.priceintelligence.core.matching.PriceComparator
import com.farshid78.priceintelligence.openUrl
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

data class SearchUiState(
    val query: String = "",
    val loading: Boolean = false,
    val cancelled: Boolean = false,
    val error: String? = null,
    val progress: List<SourceReport> = emptyList(),
    val scanResult: ScanResult? = null,
    val comparison: ComparisonResult? = null,
    val selectedSources: Set<String> = emptySet(),
)

class SearchViewModel(
    private val service: SearchService,
    scope: CoroutineScope? = null,
) {
    private val _scope = scope ?: CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(SearchUiState(selectedSources = service.sourceIds.toSet()))
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    // individual flows for tests that prefer them
    val query: MutableStateFlow<String> = MutableStateFlow("")
    val loading: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val cancelled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val error: MutableStateFlow<String?> = MutableStateFlow(null)
    val progress: MutableStateFlow<List<SourceReport>> = MutableStateFlow(emptyList())
    val scanResult: MutableStateFlow<ScanResult?> = MutableStateFlow(null)
    val comparison: MutableStateFlow<ComparisonResult?> = MutableStateFlow(null)

    private var job: Job? = null

    constructor(connectors: List<com.farshid78.priceintelligence.core.connectors.StoreConnector>, scope: CoroutineScope? = null) :
        this(com.farshid78.priceintelligence.core.search.ScanSearchService(connectors), scope)

    constructor(searchFn: suspend (String) -> ScanResult, scope: CoroutineScope? = null) :
        this(com.farshid78.priceintelligence.core.search.FunctionSearchService(searchFn), scope)

    init {
        // sync initial
        query.value = _state.value.query
    }

    fun setQuery(q: String) {
        _state.value = _state.value.copy(query = q)
        query.value = q
    }

    fun toggleSource(id: String) {
        val cur = _state.value.selectedSources
        val next = if (id in cur) cur - id else cur + id
        _state.value = _state.value.copy(selectedSources = next)
    }

    fun search(q: String = _state.value.query) {
        if (q.isBlank()) return
        setQuery(q)
        job?.cancel()
        _state.value = _state.value.copy(loading = true, cancelled = false, error = null, progress = emptyList(), scanResult = null, comparison = null)
        loading.value = true; cancelled.value = false; error.value = null; progress.value = emptyList(); scanResult.value = null; comparison.value = null
        job = _scope.launch {
            try {
                val params = ScanParams(sources = _state.value.selectedSources)
                val result = service.search(q, params)
                val comp = service.compare(result, q)
                _state.value = _state.value.copy(loading = false, scanResult = result, comparison = comp, progress = result.sources)
                scanResult.value = result; comparison.value = comp; progress.value = result.sources; loading.value = false
            } catch (e: kotlinx.coroutines.CancellationException) {
                _state.value = _state.value.copy(loading = false, cancelled = true)
                cancelled.value = true; loading.value = false
                throw e
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message ?: "خطا")
                error.value = e.message ?: "خطا"; loading.value = false
            }
        }
    }

    fun cancel() { job?.cancel() }

    fun close() { _scope.cancel() }

    fun loadLast() {
        val items = service.lastResults()
        if (items.isEmpty()) return
        val result = ScanResult(ScanStatus.SUCCESS, emptyList(), items)
        val comp = service.compare(result, "")
        _state.value = _state.value.copy(scanResult = result, comparison = comp)
        scanResult.value = result; comparison.value = comp
    }
}

typealias SearchState = SearchViewModel
typealias SearchController = SearchViewModel
typealias SearchPresenter = SearchViewModel

@Composable
fun SearchScreen(onSearch: (String) -> Unit = {}) {
    val service = remember { defaultSearchService() }
    val vm = remember { SearchViewModel(service) }
    val st by vm.state.collectAsState()
    var query by remember { mutableStateOf(st.query) }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("جستجو", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; vm.setQuery(it) },
            label = { Text("نام کالا، برند، مدل…") },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("منابع:", style = MaterialTheme.typography.bodyMedium)
        st.selectedSources.let { sel ->
            service.sourceIds.forEach { id ->
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = id in sel, onCheckedChange = { vm.toggleSource(id) })
                    Text(id)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.search(query); onSearch(query) }) { Text("جستجو") }
            if (st.loading) {
                Button(onClick = { vm.cancel() }) { Text("لغو") }
            }
        }
        if (st.loading) {
            CircularProgressIndicator()
            st.progress.forEach { r ->
                Text("${r.sourceId}: ${r.status}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun SearchResultsScreen(query: String = "") {
    val db = LocalDatabase.current
    val service = remember { com.farshid78.priceintelligence.core.search.ScanSearchService(listOf(com.farshid78.priceintelligence.connectors.digikala.DigikalaConnector(), com.farshid78.priceintelligence.connectors.technolife.TechnolifeConnector()), com.farshid78.priceintelligence.core.search.ScanResultRepository(db)) }
    val vm = remember { SearchViewModel(service) }
    val st by vm.state.collectAsState()
    var sortAsc by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<com.farshid78.priceintelligence.core.matching.CandidateOffer?>(null) }
    // trigger search on query change
    androidx.compose.runtime.LaunchedEffect(query) {
        if (query.isNotBlank()) vm.search(query) else vm.loadLast()
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("نتایج: $query", style = MaterialTheme.typography.titleLarge)
        selected?.let { c ->
            ProductPage(title = c.title, source = c.source, priceMinor = c.priceMinor, url = c.id ?: "", thumbnailUrl = null)
            TextButton(onClick = { selected = null }) { Text("بازگشت به نتایج") }
            return@Column
        }
        if (st.loading) {
            CircularProgressIndicator()
            st.progress.forEach { r ->
                Text("${r.sourceId}: ${r.status} — ${r.found} یافت، ${r.valid} معتبر", style = MaterialTheme.typography.bodySmall)
            }
        }
        st.scanResult?.sources?.let { reps ->
            if (reps.isNotEmpty()) {
                Text("منابع:", style = MaterialTheme.typography.bodyMedium)
                reps.forEach { r ->
                    Text("${r.sourceId}: ${r.status} — ${r.found} یافت، ${r.valid} معتبر", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        st.error?.let { ErrorState(it) { vm.search(query) } }
        if (st.cancelled) Text("جستجو لغو شد", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
        if (!st.loading && st.scanResult != null && st.comparison == null) EmptyState("نتیجه‌ای یافت نشد")
        st.comparison?.let { comp ->
            Text("تطبیق قطعی", style = MaterialTheme.typography.titleMedium)
            if (comp.cheapestExact != null) {
                Text("ارزان‌ترین: ${formatPrice(comp.cheapestExact.priceMinor)} ریال — ${comp.cheapestExact.source}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مرتب‌سازی:", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { sortAsc = true }) { Text(if (sortAsc) "ارزان→گران ✓" else "ارزان→گران") }
                TextButton(onClick = { sortAsc = false }) { Text(if (!sortAsc) "گران→ارزان ✓" else "گران→ارزان") }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(if (sortAsc) comp.exactSorted else comp.exactSorted.sortedByDescending { it.priceMinor }) { c ->
                    OfferRow(c, highlight = c === comp.cheapestExact, onSelect = { selected = c })
                }
                item {
                    Text("تطبیق احتمالی", style = MaterialTheme.typography.titleMedium)
                }
                items(comp.probable) { c ->
                    OfferRow(c, highlight = false, onSelect = { selected = c })
                }
                if (comp.unknowns.isNotEmpty()) {
                    item {
                        Text("نامشخص", style = MaterialTheme.typography.titleMedium)
                    }
                    items(comp.unknowns) { (c, reason) ->
                        OfferRow(c, highlight = false, extra = reason, onSelect = { selected = c })
                    }
                }
            }
        }
        if (st.loading) {
            TextButton(onClick = { vm.cancel() }) { Text("لغو") }
        }
    }
}

@Composable
private fun OfferRow(c: CandidateOffer, highlight: Boolean, extra: String? = null, onSelect: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(c.title, style = MaterialTheme.typography.bodyLarge)
        Text("فروشگاه: ${c.source}", style = MaterialTheme.typography.bodyMedium)
        Text("قیمت: ${formatPrice(c.priceMinor)} ریال", style = MaterialTheme.typography.bodyMedium)
        Text("موجودی: ${stockLabel(c.stockStatus)}", style = MaterialTheme.typography.bodySmall)
        Text("ارسال: ${if (c.shippingMinor == null) "نامشخص" else formatPrice(c.shippingMinor) + " ریال"}", style = MaterialTheme.typography.bodySmall)
        if (extra != null) Text("دلیل: $extra", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = { c.id?.let { if (it.isNotBlank()) openUrl(it) } }) { Text("باز کردن لینک") }
        TextButton(onClick = onSelect) { Text("جزئیات") }
    }
}

private fun stockLabel(s: com.farshid78.priceintelligence.core.matching.StockStatus): String = when (s) {
    com.farshid78.priceintelligence.core.matching.StockStatus.IN_STOCK -> "موجود"
    com.farshid78.priceintelligence.core.matching.StockStatus.OUT_OF_STOCK -> "ناموجود"
    com.farshid78.priceintelligence.core.matching.StockStatus.UNKNOWN -> "نامشخص"
}

private fun formatPrice(v: Long): String {
    val s = v.toString()
    val sb = StringBuilder()
    var i = 0
    val len = s.length
    for (ch in s) {
        if (i > 0 && (len - i) % 3 == 0) sb.append(',')
        sb.append(ch)
        i++
    }
    return sb.toString()
}
@Composable
fun ProductPage(title: String, source: String, priceMinor: Long, url: String, thumbnailUrl: String? = null) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!thumbnailUrl.isNullOrBlank()) {
            RemoteImage(
                url = thumbnailUrl,
                contentDescription = title,
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text("فروشگاه: $source", style = MaterialTheme.typography.bodyMedium)
        Text("قیمت: ${formatPrice(priceMinor)} ریال", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
        if (!url.isBlank()) {
            Text("لینک: $url", style = MaterialTheme.typography.bodySmall)
        }
    }
}
