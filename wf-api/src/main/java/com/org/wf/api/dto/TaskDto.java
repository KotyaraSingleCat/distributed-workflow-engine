package com.org.wf.api.dto;

import java.util.List;
import java.util.UUID;

public record TaskDto(
        UUID id,
        UUID workflowId,
        String type,
        String status,
        List<UUID>dependencies,
        String payload
) {
}
