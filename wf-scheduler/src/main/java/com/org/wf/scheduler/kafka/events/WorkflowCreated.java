package com.org.wf.scheduler.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record WorkflowCreated(
        UUID workflowId,
        String name,
        Instant timestamp
) {
}
