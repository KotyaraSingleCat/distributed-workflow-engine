package com.org.wf.api.repository

import com.org.wf.api.dao.Workflow
import org.springframework.data.repository.CrudRepository
import java.util.UUID

interface WorkflowRepository : CrudRepository<Workflow, UUID>