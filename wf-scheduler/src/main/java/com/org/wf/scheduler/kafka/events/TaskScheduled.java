package com.org.wf.scheduler.kafka.events;

import java.time.Instant;
import java.util.UUID;

public record TaskScheduled (
        UUID workflowId,
        UUID taskId,
        Instant scheduledAt,
        Integer attempt
) {}
