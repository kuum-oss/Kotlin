package com.example.taskplatform.workerservice.queue

import com.example.taskplatform.shared.model.Task
import com.example.taskplatform.shared.model.TaskStatus
import com.example.taskplatform.shared.model.TaskType
import com.example.taskplatform.workerservice.execution.TaskLease
import com.example.taskplatform.workerservice.execution.TaskLeaseSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock
import kotlinx.serialization.json.buildJsonObject
import java.util.UUID

class InMemoryTaskLeaseSource : TaskLeaseSource {
    override fun leases(): Flow<TaskLease> = flow {
        while (true) {
            delay(1_000)
            val now = Clock.System.now()
            emit(
                TaskLease(
                    task = Task(
                        id = UUID.randomUUID(),
                        type = TaskType.HTTP_JOB,
                        payload = buildJsonObject {},
                        priority = 0,
                        status = TaskStatus.QUEUED,
                        retries = 0,
                        version = 0,
                        createdAt = now,
                        updatedAt = now,
                    ),
                    leaseToken = UUID.randomUUID().toString(),
                ),
            )
        }
    }

    override suspend fun ack(lease: TaskLease) = Unit
    override suspend fun nack(lease: TaskLease, cause: Throwable) = Unit
    override suspend fun checkpoint(lease: TaskLease, checkpoint: String) = Unit
}
