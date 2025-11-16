package com.org.wf.api.dao

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime
import java.util.UUID

@Table("EXECUTIONS")
data class Execution(
    @Id val id: UUID? = null,
    val taskId: UUID,
    val attempt: Int,
    val startedAt: LocalDateTime = LocalDateTime.now(),
    val finishedAt: LocalDateTime? = null,
    val result: String? = null,
    val error: String? = null
)
