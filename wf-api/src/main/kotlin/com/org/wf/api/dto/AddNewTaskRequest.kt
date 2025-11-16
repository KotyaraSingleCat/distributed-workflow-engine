package com.org.wf.api.dto

import jakarta.validation.constraints.NotBlank

data class AddNewTaskRequest(
    @field:NotBlank val name: String,
    val type: String,
    val payload: String? = null,
    val dependsOn: List<String>,
    val timeoutSec: Int? = 300,
    val maxAttempts: Int? = 3
)
