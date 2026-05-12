package com.example.taskplatform.workerservice.execution

import com.example.taskplatform.shared.model.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore

interface TaskLeaseSource {
    fun leases(): Flow<TaskLease>
    suspend fun ack(lease: TaskLease)
    suspend fun nack(lease: TaskLease, cause: Throwable)
    suspend fun checkpoint(lease: TaskLease, checkpoint: String)
}

data class TaskLease(
    val task: Task,
    val leaseToken: String,
)

class WorkerRuntime(
    private val scope: CoroutineScope,
    private val leaseSource: TaskLeaseSource,
    private val executor: TaskExecutor,
    private val parallelism: Int,
) {
    private val semaphore = Semaphore(parallelism)
    private var job: Job? = null

    fun start() {
        job = scope.launch {
            leaseSource.leases().collect { lease ->
                semaphore.acquire()
                launch {
                    try {
                        process(lease)
                    } finally {
                        semaphore.release()
                    }
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
    }

    private suspend fun process(lease: TaskLease) {
        runCatching {
            leaseSource.checkpoint(lease, "started")
            executor.execute(lease.task).getOrThrow()
            leaseSource.checkpoint(lease, "completed")
            leaseSource.ack(lease)
        }.onFailure { cause ->
            leaseSource.nack(lease, cause)
        }
    }
}
