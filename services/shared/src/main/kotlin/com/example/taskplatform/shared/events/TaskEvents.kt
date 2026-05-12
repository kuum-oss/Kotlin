package com.example.taskplatform.shared.events

import com.example.taskplatform.shared.model.TaskStatus
import com.example.taskplatform.shared.model.TaskType
import com.example.taskplatform.shared.model.UuidSerializer
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import java.util.UUID

@Serializable
sealed interface TaskEvent {
    @Serializable(with = UuidSerializer::class)
    val taskId: UUID
    val occurredAt: Instant
}

@Serializable
data class TaskCreatedEvent(
    @Serializable(with = UuidSerializer::class)
    override val taskId: UUID,
    val type: TaskType,
    val payload: JsonObject,
    val priority: Int,
    override val occurredAt: Instant,
) : TaskEvent

@Serializable
data class TaskStatusChangedEvent(
    @Serializable(with = UuidSerializer::class)
    override val taskId: UUID,
    val previousStatus: TaskStatus,
    val nextStatus: TaskStatus,
    val reason: String? = null,
    override val occurredAt: Instant,
) : TaskEvent

@Serializable
data class TaskRetryScheduledEvent(
    @Serializable(with = UuidSerializer::class)
    override val taskId: UUID,
    val attempt: Int,
    val runAfter: Instant,
    override val occurredAt: Instant,
) : TaskEvent
