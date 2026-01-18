package com.org.wf.api.repository.dao;

import com.org.wf.api.entity.ExecutionEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

public interface CrudExecutionRepository extends CrudRepository<ExecutionEntity, UUID> {

    Optional<ExecutionEntity> findByWorkflowIdAndTaskIdAndWorkerId(UUID workflowId, UUID taskId, long workerId);
}
