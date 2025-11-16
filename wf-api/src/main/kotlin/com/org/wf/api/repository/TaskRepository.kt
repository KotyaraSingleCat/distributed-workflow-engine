package com.org.wf.api.repository

import com.org.wf.api.dao.Task
import org.springframework.data.repository.CrudRepository
import java.util.UUID

interface TaskRepository : CrudRepository<Task, UUID> {
    fun findByWorkflowId(workflowId: UUID): List<Task>
}