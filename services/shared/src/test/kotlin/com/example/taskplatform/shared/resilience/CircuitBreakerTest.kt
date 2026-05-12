package com.example.taskplatform.shared.resilience

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CircuitBreakerTest {
    @Test
    fun `opens after configured failure threshold`() =
        runTest {
            val breaker = CircuitBreaker(failureThreshold = 2)

            repeat(2) {
                val result = runCatching { breaker.execute<Unit> { error("boom") } }
                assertTrue(result.exceptionOrNull() is IllegalStateException)
            }

            assertEquals(CircuitState.OPEN, breaker.state)
            val result = runCatching { breaker.execute { Unit } }
            assertTrue(result.exceptionOrNull() is CircuitOpenException)
        }
}
