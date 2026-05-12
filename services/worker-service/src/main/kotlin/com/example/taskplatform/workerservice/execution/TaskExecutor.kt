package com.example.taskplatform.workerservice.execution

import com.example.taskplatform.shared.model.Task
import com.example.taskplatform.shared.model.TaskType
import kotlinx.coroutines.delay
import org.slf4j.Logger

class TaskExecutor(
    private val logger: Logger,
) {
    suspend fun execute(task: Task): Result<Unit> = runCatching {
        logger.info("task_execution_started taskId={} type={}", task.id, task.type)
        when (task.type) {
            TaskType.HTTP_JOB -> delay(25)
            TaskType.FILE_PROCESSING -> delay(50)
            TaskType.DATA_AGGREGATION -> delay(75)
            TaskType.AI_INFERENCE -> delay(100)
            TaskType.CUSTOM_SCRIPT -> delay(50)
        }
        logger.info("task_execution_completed taskId={}", task.id)
    }
}
