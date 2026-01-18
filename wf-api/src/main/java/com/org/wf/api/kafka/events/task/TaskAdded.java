package com.org.wf.api.kafka.events.task;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(
        name = "TaskAdded",
        description = "Event published when a task is added to a workflow"
)
public record TaskAdded(
        UUID workflowId,
        UUID taskId,
        String type,
        List<UUID> dependsOn,
        Instant timestamp
) {
}
