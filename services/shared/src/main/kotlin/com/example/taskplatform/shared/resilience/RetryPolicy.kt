package com.example.taskplatform.shared.resilience

import kotlin.math.pow
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

data class RetryPolicy(
    val maxAttempts: Int = 5,
    val initialDelay: Duration = 250.milliseconds,
    val maxDelay: Duration = 30.seconds,
    val multiplier: Double = 2.0,
    val jitterRatio: Double = 0.2,
) {
    fun nextDelay(attempt: Int): Duration {
        require(attempt >= 1) { "attempt must be positive" }
        val exponential = initialDelay * multiplier.pow((attempt - 1).toDouble())
        val capped = minOf(exponential, maxDelay)
        val jitterWindow = capped.inWholeMilliseconds * jitterRatio
        val jitter = Random.nextDouble(-jitterWindow, jitterWindow).milliseconds
        return maxOf(0.milliseconds, capped + jitter)
    }

    fun shouldRetry(attempt: Int): Boolean = attempt < maxAttempts
}
