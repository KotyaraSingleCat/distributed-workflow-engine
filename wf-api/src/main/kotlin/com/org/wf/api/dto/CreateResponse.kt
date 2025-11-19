package com.org.wf.api.dto

import com.org.wf.api.domain.WorkflowStatus
import java.time.LocalDateTime
import java.util.UUID

data class CreateResponse (
    val id: UUID,
    val name: String,
    val status: WorkflowStatus,
    val createdAt: LocalDateTime
)