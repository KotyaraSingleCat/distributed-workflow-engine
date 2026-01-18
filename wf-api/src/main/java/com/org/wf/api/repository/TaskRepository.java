package com.org.wf.api.repository;

import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.TaskStatus;

import java.util.List;
import java.util.UUID;

public interface TaskRepository {

    Task save(Task task);

    List<Task> findByWorkflowId(UUID id);

    Task findById(UUID id);

    void updateStatus(UUID id, TaskStatus status);
}
