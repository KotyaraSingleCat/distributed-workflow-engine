package com.org.wf.api.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class AddNewTaskRequest(
    @field:NotBlank val name: String,
    @field:NotBlank val type: String,
    val payload: String? = null,
    val dependsOn: List<String>,
    @field:Min(1)  val timeoutSec: Int = 300,
    @field:Min(1)  val maxAttempts: Int = 3
)
