package com.org.wf.api.kafka.events;

import java.time.Instant;
import java.util.UUID;

public interface TaskFinished {
    UUID workflowId();
    UUID taskId();
    long workerId();
    Instant finishedAt();
    ExecutionResult status();
}
