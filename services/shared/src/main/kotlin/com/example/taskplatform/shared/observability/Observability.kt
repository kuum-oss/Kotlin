package com.example.taskplatform.shared.observability

import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.request.header
import io.ktor.server.response.header
import io.ktor.util.AttributeKey
import java.util.UUID

const val CORRELATION_ID_HEADER = "X-Correlation-Id"
val CORRELATION_ID_ATTRIBUTE: AttributeKey<String> = AttributeKey("CorrelationId")

fun Application.installCorrelationIds() {
    intercept(ApplicationCallPipeline.Plugins) {
        val correlationId = call.request.header(CORRELATION_ID_HEADER) ?: UUID.randomUUID().toString()
        call.attributes.put(CORRELATION_ID_ATTRIBUTE, correlationId)
        call.response.header(CORRELATION_ID_HEADER, correlationId)
    }
}
