package com.example.taskplatform.taskservice.storage

import com.example.taskplatform.shared.model.Task
import com.example.taskplatform.shared.model.TaskStatus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Instant
import java.util.UUID

class InMemoryTaskRepository : TaskRepository {
    private val mutex = Mutex()
    private val tasks = linkedMapOf<UUID, Task>()
    private val idempotencyIndex = mutableMapOf<String, UUID>()

    override suspend fun create(task: Task, idempotencyKey: String?): Task = mutex.withLock {
        if (idempotencyKey != null) {
            idempotencyIndex[idempotencyKey]?.let { existingId -> return@withLock tasks.getValue(existingId) }
            idempotencyIndex[idempotencyKey] = task.id
        }
        tasks[task.id] = task
        task
    }

    override suspend fun findById(id: UUID): Task? = mutex.withLock {
        tasks[id]
    }

    override suspend fun updateStatus(
        id: UUID,
        status: TaskStatus,
        expectedVersion: Long,
        updatedAt: Instant,
    ): Task = mutex.withLock {
        val current = tasks[id] ?: throw NoSuchElementException("Task '$id' was not found")
        check(current.version == expectedVersion) { "Optimistic lock conflict for task '$id'" }
        val updated = current.copy(status = status, version = current.version + 1, updatedAt = updatedAt)
        tasks[id] = updated
        updated
    }
}
