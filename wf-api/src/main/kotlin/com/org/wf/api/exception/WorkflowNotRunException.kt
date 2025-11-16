package com.org.wf.api.exception

import java.util.UUID

class WorkflowNotRunException(id: UUID) : RuntimeException("Workflow with id $id not running")