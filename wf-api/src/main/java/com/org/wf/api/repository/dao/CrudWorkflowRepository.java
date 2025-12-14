package com.org.wf.api.repository.dao;

import com.org.wf.api.entity.WorkflowEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface CrudWorkflowRepository extends CrudRepository<WorkflowEntity, UUID> {
}
