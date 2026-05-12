package com.example.taskplatform.taskservice.api

import com.example.taskplatform.shared.model.CreateTaskRequest
import com.example.taskplatform.shared.model.TaskResponse
import com.example.taskplatform.taskservice.service.TaskService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.util.UUID

fun Route.taskRoutes(taskService: TaskService) {
    route("/api/v1/tasks") {
        post {
            val request = call.receive<CreateTaskRequest>()
            val task = taskService.create(request)
            call.respond(HttpStatusCode.Accepted, TaskResponse(task))
        }

        get("/{id}") {
            val task = taskService.get(call.taskId())
            call.respond(TaskResponse(task))
        }

        delete("/{id}") {
            val task = taskService.cancel(call.taskId())
            call.respond(TaskResponse(task))
        }

        post("/{id}/retry") {
            val task = taskService.retry(call.taskId())
            call.respond(HttpStatusCode.Accepted, TaskResponse(task))
        }
    }
}

private fun io.ktor.server.application.ApplicationCall.taskId(): UUID =
    UUID.fromString(parameters["id"] ?: throw IllegalArgumentException("Task id is required"))
