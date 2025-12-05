package com.org.wf.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWorkflowRequest(

        @NotBlank
        @Size(min = 1, max = 255)
        String name
) {
}
