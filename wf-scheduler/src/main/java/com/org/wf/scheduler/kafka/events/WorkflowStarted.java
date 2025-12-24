package com.org.wf.scheduler.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record WorkflowStarted(
        UUID workflowId,
        Instant timestamp
) {
}
