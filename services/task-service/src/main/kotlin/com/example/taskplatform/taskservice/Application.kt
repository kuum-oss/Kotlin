package com.example.taskplatform.taskservice

import com.example.taskplatform.shared.model.ErrorResponse
import com.example.taskplatform.shared.observability.CORRELATION_ID_ATTRIBUTE
import com.example.taskplatform.shared.observability.CORRELATION_ID_HEADER
import com.example.taskplatform.shared.observability.installCorrelationIds
import com.example.taskplatform.taskservice.api.taskRoutes
import com.example.taskplatform.taskservice.queue.LoggingTaskEventPublisher
import com.example.taskplatform.taskservice.service.TaskService
import com.example.taskplatform.taskservice.storage.InMemoryTaskRepository
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = System.getenv("PORT")?.toInt() ?: 8081) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = false
            prettyPrint = false
            encodeDefaults = true
        })
    }
    install(CallLogging)
    installCorrelationIds()
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse("BAD_REQUEST", cause.message ?: "Invalid request", correlationId(call)),
            )
        }
        exception<NoSuchElementException> { call, cause ->
            call.respond(
                HttpStatusCode.NotFound,
                ErrorResponse("NOT_FOUND", cause.message ?: "Resource not found", correlationId(call)),
            )
        }
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("INTERNAL_ERROR", "Unexpected server error", correlationId(call)),
            )
        }
    }

    val taskService = TaskService(
        repository = InMemoryTaskRepository(),
        eventPublisher = LoggingTaskEventPublisher(environment.log),
    )

    routing {
        get("/healthz") { call.respondText("ok") }
        get("/readyz") { call.respondText("ready") }
        taskRoutes(taskService)
    }
}

private fun correlationId(call: io.ktor.server.application.ApplicationCall): String =
    if (call.attributes.contains(CORRELATION_ID_ATTRIBUTE)) {
        call.attributes[CORRELATION_ID_ATTRIBUTE]
    } else {
        call.request.headers[CORRELATION_ID_HEADER] ?: "unknown"
    }
