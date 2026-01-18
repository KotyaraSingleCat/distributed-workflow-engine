package com.org.wf.api.repository;

import com.org.wf.api.domain.Execution;

import java.util.UUID;

public interface ExecutionRepository {

    Execution save(Execution execution);

    Execution findById(UUID id);

    Execution findByWorkflowIdAndTaskIdAndWorkerId(UUID workflowId, UUID taskId, long workerId);
}
