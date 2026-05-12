package com.example.taskplatform.workerservice

import com.example.taskplatform.shared.observability.installCorrelationIds
import com.example.taskplatform.workerservice.execution.TaskExecutor
import com.example.taskplatform.workerservice.execution.WorkerRuntime
import com.example.taskplatform.workerservice.queue.InMemoryTaskLeaseSource
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

fun main() {
    embeddedServer(Netty, port = System.getenv("PORT")?.toInt() ?: 8082) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(CallLogging)
    installCorrelationIds()

    val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val runtime = WorkerRuntime(
        scope = workerScope,
        leaseSource = InMemoryTaskLeaseSource(),
        executor = TaskExecutor(environment.log),
        parallelism = System.getenv("WORKER_PARALLELISM")?.toInt() ?: 64,
    )
    runtime.start()

    monitor.subscribe(ApplicationStopped) {
        runtime.stop()
        workerScope.cancel()
    }

    routing {
        get("/healthz") { call.respondText("ok") }
        get("/readyz") { call.respondText("ready") }
    }
}
