-- =========================
-- PROCESSED_EVENTS
-- =========================
CREATE TABLE processed_events (
    event_id     UUID PRIMARY KEY,
    event_type   TEXT NOT NULL,
    workflow_id  UUID,
    task_id      UUID,
    processed_at TIMESTAMP NOT NULL
);
