package com.org.wf.api.repository;

import com.org.wf.api.domain.Workflow;

import java.util.List;
import java.util.UUID;

public interface WorkflowRepository {

    Workflow save(Workflow workflow);

    Workflow findById(UUID id);

    List<Workflow> findAll();
}
