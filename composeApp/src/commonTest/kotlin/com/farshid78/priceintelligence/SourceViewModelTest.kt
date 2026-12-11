package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.sources.SourceService
import com.farshid78.priceintelligence.core.sources.SourceStatus
import com.farshid78.priceintelligence.core.sources.defaultSourceService
import com.farshid78.priceintelligence.ui.SourceViewModel
import com.farshid78.priceintelligence.connectors.fake.FakeStoreConnector
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SourceViewModelTest {

    @Test
    fun addSourceDefined() = runBlocking {
        val vm = SourceViewModel(SourceService(emptyMap()))
        vm.setName("MySource")
        vm.setBaseUrl("https://example.com")
        vm.add()
        val s = vm.state.value.sources.first()
        assertEquals(SourceStatus.DEFINED, s.status)
    }

    @Test
    fun blankUrlNeedsConfig() = runBlocking {
        val vm = SourceViewModel(SourceService(emptyMap()))
        vm.setName("MySource")
        vm.setBaseUrl("")
        vm.add()
        val s = vm.state.value.sources.first()
        assertEquals(SourceStatus.NEEDS_CONFIG, s.status)
    }

    @Test
    fun noConnectorNeverOperational() = runBlocking {
        val vm = SourceViewModel(SourceService(emptyMap()))
        vm.setName("Unknown")
        vm.setBaseUrl("https://example.com")
        vm.add()
        val id = vm.state.value.sources.first().id
        vm.testConnection(id)
        kotlinx.coroutines.delay(100)
        val s = vm.state.value.sources.first()
        assertTrue(s.status != SourceStatus.CONNECTED && s.status != SourceStatus.SEARCH_OK)
    }

    @Test
    fun connectorSuccessConnected() = runBlocking {
        val fake = FakeStoreConnector(storeId = "fake-store", shouldFail = false)
        val svc = SourceService(mapOf("fake-store" to fake))
        val vm = SourceViewModel(svc)
        vm.setName("fake-store")
        vm.setBaseUrl("https://fake.example.com")
        vm.add()
        val id = vm.state.value.sources.first().id
        vm.testConnection(id)
        kotlinx.coroutines.delay(100)
        val s = vm.state.value.sources.first()
        assertEquals(SourceStatus.CONNECTED, s.status)
    }

    @Test
    fun toggleDisabled() = runBlocking {
        val vm = SourceViewModel(SourceService(emptyMap()))
        vm.setName("S")
        vm.setBaseUrl("https://x.com")
        vm.add()
        val id = vm.state.value.sources.first().id
        vm.toggle(id)
        val s = vm.state.value.sources.first()
        assertEquals(SourceStatus.DISABLED, s.status)
        assertEquals(false, s.isActive)
    }

    @Test
    fun deleteRemoves() = runBlocking {
        val vm = SourceViewModel(SourceService(emptyMap()))
        vm.setName("S")
        vm.setBaseUrl("https://x.com")
        vm.add()
        val id = vm.state.value.sources.first().id
        vm.delete(id)
        assertEquals(0, vm.state.value.sources.size)
    }
}