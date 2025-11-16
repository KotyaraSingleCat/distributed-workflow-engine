package com.org.wf.api.repository

import com.org.wf.api.dao.Execution
import org.springframework.data.repository.CrudRepository
import java.util.UUID

interface ExecutionRepository : CrudRepository<Execution, UUID>