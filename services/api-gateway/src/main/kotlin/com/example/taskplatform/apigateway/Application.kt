package com.example.taskplatform.apigateway

import com.example.taskplatform.shared.observability.installCorrelationIds
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receiveText
import io.ktor.server.response.respondText
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = System.getenv("PORT")?.toInt() ?: 8080) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = false })
    }
    install(CallLogging)
    installCorrelationIds()

    val taskServiceUrl =
        environment.config.propertyOrNull("taskService.url")?.getString()
            ?: System.getenv("TASK_SERVICE_URL")
            ?: "http://localhost:8081"
    val client = HttpClient(CIO)
    monitor.subscribe(ApplicationStopped) {
        client.close()
    }

    routing {
        get("/healthz") {
            call.respondText("ok")
        }
        get("/readyz") {
            call.respondText("ready")
        }
        get("/") {
            call.respondText(
                "Distributed Task Processing Platform API Gateway",
                status = HttpStatusCode.OK,
            )
        }
        post("/api/v1/tasks") {
            val upstream =
                client.post("$taskServiceUrl/api/v1/tasks") {
                    header(
                        HttpHeaders.ContentType,
                        call.request.headers[HttpHeaders.ContentType] ?: "application/json",
                    )
                    setBody(call.receiveText())
                }
            call.respondText(upstream.body<String>(), upstream.contentType(), upstream.status)
        }
        get("/api/v1/tasks/{id}") {
            val id = requireNotNull(call.parameters["id"])
            val upstream = client.get("$taskServiceUrl/api/v1/tasks/$id")
            call.respondText(upstream.body<String>(), upstream.contentType(), upstream.status)
        }
        delete("/api/v1/tasks/{id}") {
            val id = requireNotNull(call.parameters["id"])
            val upstream = client.delete("$taskServiceUrl/api/v1/tasks/$id")
            call.respondText(upstream.body<String>(), upstream.contentType(), upstream.status)
        }
        post("/api/v1/tasks/{id}/retry") {
            val id = requireNotNull(call.parameters["id"])
            val upstream = client.post("$taskServiceUrl/api/v1/tasks/$id/retry")
            call.respondText(upstream.body<String>(), upstream.contentType(), upstream.status)
        }
    }
}
