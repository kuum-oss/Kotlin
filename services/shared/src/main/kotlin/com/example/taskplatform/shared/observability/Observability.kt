package com.example.taskplatform.shared.observability

import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.request.header
import io.ktor.server.response.header
import io.ktor.util.AttributeKey
import java.util.UUID

const val CorrelationIdHeader = "X-Correlation-Id"
val CorrelationIdAttribute: AttributeKey<String> = AttributeKey("CorrelationId")

fun Application.installCorrelationIds() {
    intercept(ApplicationCallPipeline.Plugins) {
        val correlationId = call.request.header(CorrelationIdHeader) ?: UUID.randomUUID().toString()
        call.attributes.put(CorrelationIdAttribute, correlationId)
        call.response.header(CorrelationIdHeader, correlationId)
    }
}
