package com.org.wf.api.exception

import java.util.UUID

class EntityNotFoundException(id: UUID, entity: String) : RuntimeException("$entity with id $id not found")