package com.example.taskplatform.shared.resilience

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

enum class CircuitState {
    CLOSED,
    OPEN,
    HALF_OPEN,
}

class CircuitBreaker(
    private val failureThreshold: Int = 10,
    private val recoveryTimeout: Duration = 30.seconds,
    private val clock: Clock = Clock.System,
) {
    private val mutex = Mutex()
    private var failures: Int = 0
    private var openedAt: Instant? = null
    var state: CircuitState = CircuitState.CLOSED
        private set

    @Suppress("TooGenericExceptionCaught")
    suspend fun <T> execute(block: suspend () -> T): T {
        beforeCall()
        return try {
            block().also { onSuccess() }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            onFailure()
            throw exception
        }
    }

    private suspend fun beforeCall() = mutex.withLock {
        val opened = openedAt
        if (state == CircuitState.OPEN && opened != null) {
            val elapsed = clock.now() - opened
            if (elapsed >= recoveryTimeout) {
                state = CircuitState.HALF_OPEN
            } else {
                throw CircuitOpenException("Circuit breaker is open")
            }
        }
    }

    private suspend fun onSuccess() = mutex.withLock {
        failures = 0
        openedAt = null
        state = CircuitState.CLOSED
    }

    private suspend fun onFailure() = mutex.withLock {
        failures += 1
        if (failures >= failureThreshold || state == CircuitState.HALF_OPEN) {
            state = CircuitState.OPEN
            openedAt = clock.now()
        }
    }
}

class CircuitOpenException(message: String) : RuntimeException(message)
