package com.example.taskplatform.notificationservice

import com.example.taskplatform.shared.observability.installCorrelationIds
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun main() {
    embeddedServer(Netty, port = System.getenv("PORT")?.toInt() ?: 8084) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(CallLogging)
    installCorrelationIds()
    routing {
        get("/healthz") { call.respondText("ok") }
        get("/readyz") { call.respondText("ready") }
    }
}
