package com.example.taskplatform.taskservice.queue

import com.example.taskplatform.shared.events.TaskEvent
import org.slf4j.Logger

interface TaskEventPublisher {
    suspend fun publish(event: TaskEvent)
}

class LoggingTaskEventPublisher(
    private val logger: Logger,
) : TaskEventPublisher {
    override suspend fun publish(event: TaskEvent) {
        logger.info("task_event_published event={}", event)
    }
}
