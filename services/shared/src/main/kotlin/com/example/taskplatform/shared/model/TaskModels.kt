package com.example.taskplatform.shared.model

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import java.util.UUID

enum class TaskType {
    HTTP_JOB,
    FILE_PROCESSING,
    DATA_AGGREGATION,
    AI_INFERENCE,
    CUSTOM_SCRIPT,
}

enum class TaskStatus {
    CREATED,
    QUEUED,
    RUNNING,
    SUCCESS,
    FAILED,
    RETRYING,
    CANCELLED,
}

@Serializable
data class Task(
    @Serializable(with = UuidSerializer::class)
    val id: UUID,
    val type: TaskType,
    val payload: JsonObject,
    val priority: Int,
    val status: TaskStatus,
    val retries: Int,
    val version: Long,
    val createdAt: Instant,
    val updatedAt: Instant,
)

@Serializable
data class CreateTaskRequest(
    val type: TaskType,
    val payload: JsonObject,
    val priority: Int = 0,
    val idempotencyKey: String? = null,
)

@Serializable
data class TaskResponse(
    val task: Task,
)

@Serializable
data class ErrorResponse(
    val code: String,
    val message: String,
    val correlationId: String,
)
