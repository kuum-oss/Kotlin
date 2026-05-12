package com.example.taskplatform.shared.resilience

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class RetryPolicyTest {
    @Test
    fun `retry delay is capped by max delay`() {
        val policy =
            RetryPolicy(
                initialDelay = 100.milliseconds,
                maxDelay = 1.seconds,
                jitterRatio = 0.0,
            )

        assertTrue(policy.nextDelay(10) <= 1.seconds)
    }

    @Test
    fun `retry attempts stop at configured limit`() {
        val policy = RetryPolicy(maxAttempts = 3)

        assertTrue(policy.shouldRetry(2))
        assertFalse(policy.shouldRetry(3))
    }
}
