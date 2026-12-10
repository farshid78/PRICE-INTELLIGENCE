package com.farshid78.priceintelligence

import com.farshid78.priceintelligence.core.monitoring.AlertCondition
import com.farshid78.priceintelligence.core.monitoring.AlertDeduplicator
import com.farshid78.priceintelligence.core.monitoring.AlertEvaluator
import com.farshid78.priceintelligence.core.monitoring.JobManager
import com.farshid78.priceintelligence.core.monitoring.JobStatus
import com.farshid78.priceintelligence.core.monitoring.PriceSnapshot
import com.farshid78.priceintelligence.core.monitoring.ScanJob
import com.farshid78.priceintelligence.core.monitoring.WatchlistItem
import com.farshid78.priceintelligence.core.price.DiscountVerdict
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MonitoringTest {

    @Test
    fun targetPriceFires() {
        val item = WatchlistItem(1, 1, targetPriceMinor = 100, conditions = setOf(AlertCondition.TARGET_PRICE))
        val prev = PriceSnapshot(150, true, null, null, 0)
        val curr = PriceSnapshot(90, true, null, null, 1)
        val fired = AlertEvaluator.evaluate(item, prev, curr, 90)
        assertTrue(AlertCondition.TARGET_PRICE in fired)
    }

    @Test
    fun backInStockFires() {
        val item = WatchlistItem(1, 1, conditions = setOf(AlertCondition.BACK_IN_STOCK))
        val prev = PriceSnapshot(100, false, null, null, 0)
        val curr = PriceSnapshot(100, true, null, null, 1)
        val fired = AlertEvaluator.evaluate(item, prev, curr, 100)
        assertTrue(AlertCondition.BACK_IN_STOCK in fired)
    }

    @Test
    fun outOfStockFires() {
        val item = WatchlistItem(1, 1, conditions = setOf(AlertCondition.OUT_OF_STOCK))
        val prev = PriceSnapshot(100, true, null, null, 0)
        val curr = PriceSnapshot(100, false, null, null, 1)
        val fired = AlertEvaluator.evaluate(item, prev, curr, 100)
        assertTrue(AlertCondition.OUT_OF_STOCK in fired)
    }

    @Test
    fun percentDropFires() {
        val item = WatchlistItem(1, 1, percentDrop = 10.0, conditions = setOf(AlertCondition.PERCENT_DROP))
        val prev = PriceSnapshot(1000, true, null, null, 0)
        val curr = PriceSnapshot(850, true, null, null, 1)
        val fired = AlertEvaluator.evaluate(item, prev, curr, 850)
        assertTrue(AlertCondition.PERCENT_DROP in fired)
    }

    @Test
    fun lowestPriceFires() {
        val item = WatchlistItem(1, 1, conditions = setOf(AlertCondition.LOWEST_PRICE))
        val curr = PriceSnapshot(90, true, null, null, 1)
        val fired = AlertEvaluator.evaluate(item, null, curr, 90)
        assertTrue(AlertCondition.LOWEST_PRICE in fired)
    }

    @Test
    fun deduplicatorPreventsDuplicate() {
        val d = AlertDeduplicator()
        val k = d.key(1, AlertCondition.TARGET_PRICE, 90)
        assertFalse(d.isDuplicate(k))
        d.mark(k)
        assertTrue(d.isDuplicate(k))
    }

    @Test
    fun jobManagerEnqueueAndRun() {
        val jm = JobManager(2)
        jm.enqueue(ScanJob(1, 1, priority = 5, nextRunAt = 0, createdAt = 0))
        val j = jm.nextPending(1)
        assertEquals(1, j?.id)
        jm.markRunning(1)
        jm.markCompleted(1)
        assertEquals(JobStatus.COMPLETED, jm.all().first().status)
    }

    @Test
    fun jobManagerRetry() {
        val jm = JobManager(2)
        jm.enqueue(ScanJob(1, 1, priority = 5, nextRunAt = 0, createdAt = 0, maxRetries = 1))
        jm.markRunning(1)
        val retry = jm.markFailed(1)
        assertTrue(retry)
        assertEquals(JobStatus.PENDING, jm.all().first().status)
    }

    @Test
    fun jobManagerRecovery() {
        val jm = JobManager(2)
        jm.enqueue(ScanJob(1, 1, priority = 5, nextRunAt = 0, createdAt = 0))
        jm.markRunning(1)
        jm.recover()
        assertEquals(JobStatus.PENDING, jm.all().first().status)
    }

    @Test
    fun jobManagerDedup() {
        val jm = JobManager(2)
        jm.enqueue(ScanJob(1, 1, priority = 5, nextRunAt = 0, createdAt = 0))
        jm.enqueue(ScanJob(1, 1, priority = 5, nextRunAt = 0, createdAt = 0))
        assertEquals(1, jm.all().size)
    }

    @Test
    fun newDiscountFires() {
        val item = WatchlistItem(1, 1, conditions = setOf(AlertCondition.NEW_DISCOUNT))
        val curr = PriceSnapshot(90, true, null, DiscountVerdict.REAL_DISCOUNT_SUPPORTED, 1)
        val fired = AlertEvaluator.evaluate(item, null, curr, 90)
        assertTrue(AlertCondition.NEW_DISCOUNT in fired)
    }
}