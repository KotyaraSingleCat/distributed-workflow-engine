package com.org.wf.worker.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record TaskFailed(
        UUID workflowId,
        UUID taskId,
        UUID workerId,
        Instant finishedAt,
        String errorMessage,
        String errorCode
) {
}
