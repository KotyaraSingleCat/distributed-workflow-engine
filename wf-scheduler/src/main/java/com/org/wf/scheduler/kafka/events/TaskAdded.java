package com.org.wf.scheduler.kafka.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TaskAdded(
        UUID workflowId,
        UUID taskId,
        String type,
        List<UUID> dependsOn,
        Instant timestamp
) {
}
