-- =========================
-- WORKFLOWS
-- =========================
CREATE TABLE workflows (
    id          UUID           PRIMARY KEY,
    name        TEXT           NOT NULL,
    status      TEXT           NOT NULL CHECK (status IN ('DRAFT', 'RUNNING', 'COMPLETED', 'FAILED')),
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- =========================
-- TASKS
-- =========================
CREATE TABLE tasks (
    id           UUID         PRIMARY KEY,
    workflow_id  UUID         NOT NULL,
    type         TEXT         NOT NULL,
    status       TEXT         NOT NULL CHECK (
        status IN ('PENDING', 'READY', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED')
    ),
    payload      JSONB,

    CONSTRAINT fk_task_workflow
        FOREIGN KEY (workflow_id)
        REFERENCES workflows(id)
        ON DELETE CASCADE
);

-- =========================
-- TASK DEPENDENCIES
-- (List<UUID> dependencies)
-- =========================
CREATE TABLE task_dependencies (
    task_id            UUID NOT NULL,
    depends_on_task_id UUID NOT NULL,

    PRIMARY KEY (task_id, depends_on_task_id),

    CONSTRAINT fk_task_dependencies_task
        FOREIGN KEY (task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_task_dependencies_depends_on
        FOREIGN KEY (depends_on_task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE
);

-- =========================
-- EXECUTIONS
-- =========================
CREATE TABLE executions (
    id           UUID         PRIMARY KEY,
    workflow_id  UUID         NOT NULL,
    task_id      UUID         NOT NULL,
    started_at   TIMESTAMPTZ,
    finished_at  TIMESTAMPTZ,
    status       TEXT         NOT NULL,
    details      TEXT,

    CONSTRAINT fk_execution_workflow
        FOREIGN KEY (workflow_id)
        REFERENCES workflows(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_execution_task
        FOREIGN KEY (task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE
);

-- =========================
-- INDEXES
-- =========================
CREATE INDEX idx_tasks_workflow_id ON tasks(workflow_id);
CREATE INDEX idx_executions_workflow_id ON executions(workflow_id);
CREATE INDEX idx_executions_task_id ON executions(task_id);
