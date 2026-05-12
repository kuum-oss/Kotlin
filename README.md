# Distributed Task Processing Platform

Production-oriented Kotlin/JVM 21 multi-service scaffold for high-load asynchronous task execution.

## Services

- `api-gateway`: public edge for routing, authentication, rate limiting, and aggregation.
- `task-service`: task lifecycle API, deduplication, retries, scheduling handoff, and event publication.
- `worker-service`: coroutine-based task execution with leases, checkpoints, backpressure, and graceful shutdown.
- `scheduler-service`: delayed, recurring, and cron task orchestration.
- `notification-service`: webhooks, email, and internal task notifications.
- `shared`: domain models, events, security, observability, and resilience primitives.

## Local Build

```bash
gradle test
gradle :services:task-service:run
```

Task Service defaults to `http://localhost:8081`.

```bash
curl -X POST http://localhost:8081/api/v1/tasks \
  -H 'Content-Type: application/json' \
  -d '{"type":"HTTP_JOB","payload":{"url":"https://example.com"},"priority":10}'
```

## Infrastructure

```bash
docker compose up -d postgres redis kafka prometheus grafana
```

Kubernetes manifests live in `deploy/k8s`.

## Design Notes

This repository intentionally separates contracts from adapters. The current in-memory adapters make the services runnable without external infrastructure; PostgreSQL, Kafka, Redis, and gRPC adapters should implement the existing repository, lease, publisher, and transport interfaces.
