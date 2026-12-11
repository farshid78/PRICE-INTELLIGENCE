package com.farshid78.priceintelligence.core.monitoring

enum class JobStatus { PENDING, RUNNING, COMPLETED, FAILED, CANCELLED, PAUSED }

data class ScanJob(
    val id: Long,
    val productId: Long?,
    val priority: Int = 5,
    val nextRunAt: Long,
    val maxRetries: Int = 3,
    val retryCount: Int = 0,
    val timeoutMs: Long = 60_000,
    val status: JobStatus = JobStatus.PENDING,
    val createdAt: Long,
)

class JobManager(private val maxConcurrency: Int = 3) {
    private val jobs = mutableListOf<ScanJob>()
    private val running = mutableSetOf<Long>()

    fun enqueue(job: ScanJob) {
        if (jobs.any { it.id == job.id }) return // dedup by id
        jobs.add(job)
    }

    fun nextPending(now: Long): ScanJob? {
        if (running.size >= maxConcurrency) return null
        return jobs
            .filter { it.status == JobStatus.PENDING && it.nextRunAt <= now }
            .minByOrNull { it.priority }
    }

    fun markRunning(id: Long) { running.add(id); updateStatus(id, JobStatus.RUNNING) }

    fun markCompleted(id: Long) { running.remove(id); updateStatus(id, JobStatus.COMPLETED) }

    fun markFailed(id: Long): Boolean {
        running.remove(id)
        val job = jobs.firstOrNull { it.id == id } ?: return false
        if (job.retryCount < job.maxRetries) {
            updateRetry(id, job.retryCount + 1)
            updateStatus(id, JobStatus.PENDING)
            return true
        }
        updateStatus(id, JobStatus.FAILED)
        return false
    }

    fun cancel(id: Long) {
        running.remove(id)
        updateStatus(id, JobStatus.CANCELLED)
    }

    fun pause(id: Long) = updateStatus(id, JobStatus.PAUSED)

    fun resume(id: Long) = updateStatus(id, JobStatus.PENDING)

    fun recover() {
        // Reset RUNNING jobs to PENDING (crash recovery)
        jobs.filter { it.status == JobStatus.RUNNING }.forEach { updateStatus(it.id, JobStatus.PENDING) }
        running.clear()
    }

    fun all(): List<ScanJob> = jobs.toList()

    private fun updateStatus(id: Long, status: JobStatus) {
        val idx = jobs.indexOfFirst { it.id == id }
        if (idx >= 0) jobs[idx] = jobs[idx].copy(status = status)
    }

    private fun updateRetry(id: Long, count: Int) {
        val idx = jobs.indexOfFirst { it.id == id }
        if (idx >= 0) jobs[idx] = jobs[idx].copy(retryCount = count)
    }
}