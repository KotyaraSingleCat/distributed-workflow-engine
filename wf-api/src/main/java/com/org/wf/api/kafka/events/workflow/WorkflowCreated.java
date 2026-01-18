package com.org.wf.api.kafka.events.workflow;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(
        name = "WorkflowCreated",
        description = "Event published when a new workflow is created"
)
public record WorkflowCreated(

        @Schema(description = "Workflow identifier")
        UUID workflowId,

        @Schema(description = "Workflow name")
        String name,

        @Schema(description = "Event timestamp")
        Instant timestamp
) {
}
