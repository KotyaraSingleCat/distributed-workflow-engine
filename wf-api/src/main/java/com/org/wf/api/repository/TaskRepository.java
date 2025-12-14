package com.org.wf.api.repository;

import com.org.wf.api.domain.Task;

import java.util.List;
import java.util.UUID;

public interface TaskRepository {

    Task save(Task task);

    List<Task> findByWorkflowId(UUID id);

    Task findById(UUID id);
}
