package com.org.wf.api.dao

import com.org.wf.api.domain.TaskStatus
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime
import java.util.UUID

@Table("TASKS")
data class Task(
    @Id val id: UUID? = null,
    val workflowId: UUID,
    val name: String,
    val type: String,
    val payload: String? = null,
    val dependsOn: List<UUID> = listOf(),
    val timeoutSec: Int?,
    val maxAttempts: Int?,
    val attempt: Int?,
    var status: TaskStatus,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
