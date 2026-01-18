package com.org.wf.api.repository;

import com.org.wf.api.domain.Workflow;
import com.org.wf.api.domain.WorkflowStatus;

import java.util.List;
import java.util.UUID;

public interface WorkflowRepository {

    Workflow save(Workflow workflow);

    Workflow findById(UUID id);

    List<Workflow> findAll();

    void updateWorkflowStatus(UUID id, WorkflowStatus status);

    boolean existsNotCompletedTasks(UUID id);
}
