package com.example.taskplatform.taskservice.storage

import com.example.taskplatform.shared.model.Task
import com.example.taskplatform.shared.model.TaskStatus
import kotlinx.datetime.Instant
import java.util.UUID

interface TaskRepository {
    suspend fun create(task: Task, idempotencyKey: String?): Task
    suspend fun findById(id: UUID): Task?
    suspend fun updateStatus(id: UUID, status: TaskStatus, expectedVersion: Long, updatedAt: Instant): Task
}
