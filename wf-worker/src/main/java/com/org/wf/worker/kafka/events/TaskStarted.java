package com.org.wf.worker.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record TaskStarted(
        UUID workflowId,
        UUID taskId,
        long workerId,
        Instant startedAt
) {
}
