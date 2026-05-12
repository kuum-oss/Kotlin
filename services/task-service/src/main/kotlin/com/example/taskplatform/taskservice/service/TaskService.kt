package com.example.taskplatform.taskservice.service

import com.example.taskplatform.shared.events.TaskCreatedEvent
import com.example.taskplatform.shared.events.TaskStatusChangedEvent
import com.example.taskplatform.shared.model.CreateTaskRequest
import com.example.taskplatform.shared.model.Task
import com.example.taskplatform.shared.model.TaskStatus
import com.example.taskplatform.taskservice.queue.TaskEventPublisher
import com.example.taskplatform.taskservice.storage.TaskRepository
import kotlinx.datetime.Clock
import java.util.UUID

class TaskService(
    private val repository: TaskRepository,
    private val eventPublisher: TaskEventPublisher,
    private val clock: Clock = Clock.System,
) {
    suspend fun create(request: CreateTaskRequest): Task {
        require(request.priority in 0..100) { "priority must be between 0 and 100" }
        val now = clock.now()
        val task = Task(
            id = UUID.randomUUID(),
            type = request.type,
            payload = request.payload,
            priority = request.priority,
            status = TaskStatus.CREATED,
            retries = 0,
            version = 0,
            createdAt = now,
            updatedAt = now,
        )
        val stored = repository.create(task, request.idempotencyKey)
        eventPublisher.publish(
            TaskCreatedEvent(
                taskId = stored.id,
                type = stored.type,
                payload = stored.payload,
                priority = stored.priority,
                occurredAt = now,
            ),
        )
        val queued = transition(stored.id, TaskStatus.QUEUED, "Task accepted for queueing")
        return queued
    }

    suspend fun get(id: UUID): Task = repository.findById(id)
        ?: throw NoSuchElementException("Task '$id' was not found")

    suspend fun cancel(id: UUID): Task {
        val current = get(id)
        require(current.status !in terminalStatuses) { "Terminal task cannot be cancelled" }
        return transition(id, TaskStatus.CANCELLED, "Task cancelled by API request")
    }

    suspend fun retry(id: UUID): Task {
        val current = get(id)
        require(current.status in retryableStatuses) { "Only failed or cancelled tasks can be retried" }
        return repository.updateStatus(id, TaskStatus.RETRYING, current.version, clock.now())
            .also {
                eventPublisher.publish(
                    TaskStatusChangedEvent(
                        taskId = id,
                        previousStatus = current.status,
                        nextStatus = TaskStatus.RETRYING,
                        reason = "Manual retry requested",
                        occurredAt = clock.now(),
                    ),
                )
            }
    }

    private suspend fun transition(id: UUID, nextStatus: TaskStatus, reason: String): Task {
        val current = get(id)
        val updated = repository.updateStatus(id, nextStatus, current.version, clock.now())
        eventPublisher.publish(
            TaskStatusChangedEvent(
                taskId = id,
                previousStatus = current.status,
                nextStatus = nextStatus,
                reason = reason,
                occurredAt = clock.now(),
            ),
        )
        return updated
    }

    private companion object {
        val terminalStatuses = setOf(TaskStatus.SUCCESS, TaskStatus.FAILED, TaskStatus.CANCELLED)
        val retryableStatuses = setOf(TaskStatus.FAILED, TaskStatus.CANCELLED)
    }
}
