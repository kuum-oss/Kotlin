# ADR 0001: Event-driven task platform

## Status

Accepted

## Context

The platform must ingest high task volume, distribute work across many worker nodes, retry failures, and preserve task state for external clients.

## Decision

Use Task Service as the task lifecycle source of truth backed by PostgreSQL. Publish lifecycle events to Kafka for workers, schedulers, notifications, analytics, and audit consumers. Use Redis for short-lived distributed locks, rate limits, and worker coordination where low-latency ephemeral state is acceptable.

Workers consume partitioned Kafka topics with at-least-once delivery. Task execution is idempotent at the handler boundary, and state transitions use optimistic locking in PostgreSQL.

## Consequences

- Consumers must tolerate duplicated events.
- Task handlers require idempotency keys or checkpoint state.
- Kafka lag, retry queue depth, and optimistic lock conflicts become first-class operational metrics.
