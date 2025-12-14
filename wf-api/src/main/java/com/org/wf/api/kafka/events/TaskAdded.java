package com.org.wf.api.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record TaskAdded(
        UUID workflowId,
        UUID taskId,
        String type,
        Instant timestamp
) {
}
