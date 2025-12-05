package com.org.wf.api.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.UUID;

public record CreateTaskRequest(
        @NotBlank
        String type,
        List<UUID> dependencies,
        String payload
) {
}
