CREATE TABLE tasks (
    id UUID PRIMARY KEY,
    type TEXT NOT NULL,
    payload JSONB NOT NULL,
    priority INTEGER NOT NULL DEFAULT 0,
    status TEXT NOT NULL,
    retries INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
) PARTITION BY HASH (id);

CREATE TABLE tasks_p0 PARTITION OF tasks FOR VALUES WITH (MODULUS 2, REMAINDER 0);
CREATE TABLE tasks_p1 PARTITION OF tasks FOR VALUES WITH (MODULUS 2, REMAINDER 1);

CREATE INDEX tasks_status_priority_idx ON tasks (status, priority DESC, created_at);
CREATE INDEX tasks_updated_at_idx ON tasks (updated_at);

CREATE TABLE task_idempotency_keys (
    idempotency_key TEXT PRIMARY KEY,
    task_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE task_logs (
    id BIGSERIAL PRIMARY KEY,
    task_id UUID NOT NULL,
    status TEXT NOT NULL,
    message TEXT,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE worker_nodes (
    id UUID PRIMARY KEY,
    hostname TEXT NOT NULL,
    capacity INTEGER NOT NULL,
    running_tasks INTEGER NOT NULL DEFAULT 0,
    last_heartbeat_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE retry_queue (
    task_id UUID PRIMARY KEY,
    attempt INTEGER NOT NULL,
    run_after TIMESTAMPTZ NOT NULL,
    locked_until TIMESTAMPTZ
);

CREATE INDEX retry_queue_due_idx ON retry_queue (run_after) WHERE locked_until IS NULL;

CREATE TABLE schedules (
    id UUID PRIMARY KEY,
    task_type TEXT NOT NULL,
    payload JSONB NOT NULL,
    cron_expression TEXT,
    run_after TIMESTAMPTZ,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
