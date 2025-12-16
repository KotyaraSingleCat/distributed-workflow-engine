package com.org.wf.api.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.UUID;

public record CreateTaskRequest(
        @NotBlank
        String type,
        List<UUID> dependencies,
        JsonNode payload
) {
}
