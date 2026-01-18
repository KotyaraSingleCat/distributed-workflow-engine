package com.org.wf.api.kafka.events.workflow;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(
        name = "WorkflowStarted",
        description = "Event published when workflow execution is started"
)
public record WorkflowStarted(
        UUID workflowId,
        Instant timestamp
) {
}
