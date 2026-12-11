package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.search.ScanResult
import com.farshid78.priceintelligence.core.search.ScanStatus
import com.farshid78.priceintelligence.core.search.SourceReport
import com.farshid78.priceintelligence.core.search.SourceStatus
import com.farshid78.priceintelligence.ui.SearchViewModel
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchViewModelTest {

    @Test
    fun loadingThenResult() = runBlocking {
        val vm = SearchViewModel({ _ -> ScanResult(ScanStatus.SUCCESS, listOf(SourceReport("s", SourceStatus.SUCCESS))) })
        vm.search("q")
        // wait for completion
        kotlinx.coroutines.delay(100)
        val st = vm.state.value
        assertEquals(false, st.loading)
        assertEquals(ScanStatus.SUCCESS, st.scanResult?.status)
    }

    @Test
    fun errorState() = runBlocking {
        val vm = SearchViewModel({ _ -> throw RuntimeException("boom") })
        vm.search("q")
        kotlinx.coroutines.delay(100)
        val st = vm.state.value
        assertEquals("boom", st.error)
    }

    @Test
    fun cancelState() = runBlocking {
        val vm = SearchViewModel({ _ ->
            kotlinx.coroutines.delay(10_000)
            ScanResult(ScanStatus.SUCCESS, emptyList())
        })
        vm.search("q")
        kotlinx.coroutines.delay(50)
        vm.cancel()
        kotlinx.coroutines.delay(100)
        val st = vm.state.value
        assertTrue(st.cancelled || !st.loading)
    }
}