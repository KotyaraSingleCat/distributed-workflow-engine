package com.org.wf.api.dto

import com.org.wf.api.domain.WorkflowStatus
import java.time.LocalDateTime
import java.util.UUID

data class GetWorkflowResponse(
    val id: UUID?,
    val name: String,
    val status: WorkflowStatus,
    val createdAt: LocalDateTime,
    val tasks: List<TaskDto>
)
