package com.example.taskplatform.taskservice.service

import com.example.taskplatform.shared.events.TaskEvent
import com.example.taskplatform.shared.model.CreateTaskRequest
import com.example.taskplatform.shared.model.TaskStatus
import com.example.taskplatform.shared.model.TaskType
import com.example.taskplatform.taskservice.queue.TaskEventPublisher
import com.example.taskplatform.taskservice.storage.InMemoryTaskRepository
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.buildJsonObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TaskServiceTest {
    @Test
    fun `create persists and queues task`() =
        runTest {
            val publisher = RecordingPublisher()
            val service = TaskService(InMemoryTaskRepository(), publisher)

            val task =
                service.create(
                    CreateTaskRequest(
                        type = TaskType.HTTP_JOB,
                        payload = buildJsonObject {},
                        priority = 10,
                    ),
                )

            assertEquals(TaskStatus.QUEUED, task.status)
            assertEquals(task, service.get(task.id))
            assertTrue(publisher.events.size >= 2)
        }
}

private class RecordingPublisher : TaskEventPublisher {
    val events = mutableListOf<TaskEvent>()

    override suspend fun publish(event: TaskEvent) {
        events += event
    }
}
