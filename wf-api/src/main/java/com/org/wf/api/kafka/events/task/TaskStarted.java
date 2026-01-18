package com.org.wf.api.kafka.events.task;

import java.time.Instant;
import java.util.UUID;

public record TaskStarted(
        UUID workflowId,
        UUID taskId,
        long workerId,
        Instant startedAt
) {
}
