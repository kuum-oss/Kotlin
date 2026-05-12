# Architecture

## Service Topology

```mermaid
flowchart LR
    Client["Clients"] --> Gateway["API Gateway"]
    Gateway --> TaskService["Task Service"]
    TaskService --> Postgres[("PostgreSQL")]
    TaskService --> Kafka[("Kafka task-events")]
    Scheduler["Scheduler Service"] --> TaskService
    Kafka --> Worker["Worker Service"]
    Worker --> Redis[("Redis locks/checkpoints")]
    Worker --> Postgres
    Kafka --> Notification["Notification Service"]
    Notification --> Webhook["Webhooks / Email"]
```

## Task Lifecycle

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> QUEUED
    QUEUED --> RUNNING
    RUNNING --> SUCCESS
    RUNNING --> FAILED
    FAILED --> RETRYING
    RETRYING --> QUEUED
    CREATED --> CANCELLED
    QUEUED --> CANCELLED
    RUNNING --> CANCELLED
```

## Delivery Semantics

Kafka provides at-least-once delivery. Workers must acknowledge a lease only after checkpoint and status persistence. Task handlers should be idempotent because duplicate delivery is expected during retries, rebalances, and crash recovery.
