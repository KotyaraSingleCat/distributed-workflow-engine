package com.org.wf.api.dto

import com.org.wf.api.dao.WorkflowStatus
import java.time.LocalDateTime

data class CreateResponse (
    val name: String,
    val status: WorkflowStatus,
    val createdAt: LocalDateTime
)