package com.org.wf.api.dao

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime
import java.util.UUID

@Table("WORKFLOW")
data class Workflow(
    @Id val id: UUID,
    val name: String,
    var status: WorkflowStatus,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
