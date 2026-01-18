package com.org.wf.api.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record TaskCompleted(
        UUID workflowId,
        UUID taskId,
        long workerId,
        Instant finishedAt,
        String result
) {
}
