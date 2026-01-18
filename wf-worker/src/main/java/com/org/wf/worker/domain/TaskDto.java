package com.org.wf.worker.domain;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.UUID;

public record TaskDto(
        UUID id,
        UUID workflowId,
        String type,
        String status,
        List<UUID> dependencies,
        JsonNode payload
) {
}
