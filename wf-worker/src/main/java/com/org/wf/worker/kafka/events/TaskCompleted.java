package com.org.wf.worker.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record TaskCompleted(
        UUID workflowId,
        UUID taskId,
        UUID workerId,
        Instant finishedAt,
        String result
) {
}
