package com.org.wf.api.dto

import jakarta.validation.constraints.NotBlank

data class CreateWorkflowRequest(@field:NotBlank val name: String)
