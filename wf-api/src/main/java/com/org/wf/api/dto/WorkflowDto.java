package com.org.wf.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WorkflowDto(
        UUID id,
        String name,
        String status,
        List<TaskDto> tasks,
        Instant createdAt,
        Instant updatedAt
) {
}
