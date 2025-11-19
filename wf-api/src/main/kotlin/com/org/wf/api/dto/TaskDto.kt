package com.org.wf.api.dto

import com.org.wf.api.domain.TaskStatus
import java.time.LocalDateTime
import java.util.UUID

data class TaskDto(
    val id: UUID?,
    val name: String,
    val type: String,
    val payload: String?,
    val dependsOn: List<UUID>,
    val timeoutSec: Int?,
    val maxAttempts: Int?,
    val attempt: Int?,
    val status: TaskStatus,
    val createdAt: LocalDateTime
)
