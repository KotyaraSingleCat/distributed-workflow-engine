package com.org.wf.api.domain;

import com.org.wf.api.exception.WorkflowCannotRunException;
import com.org.wf.api.mapper.Default;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Workflow {
    UUID id;
    String name;
    WorkflowStatus status;
    List<Task> tasks;
    Instant createdAt;
    Instant updatedAt;

    public Workflow(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.status = WorkflowStatus.DRAFT;
        this.tasks = new ArrayList<>();
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @Default
    public Workflow(UUID id,
                    String name,
                    WorkflowStatus status,
                    List<Task> tasks,
                    Instant createdAt,
                    Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.tasks = tasks;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void addTask(Task task) {
        this.tasks.add(task);
        this.updatedAt = Instant.now();
    }

    public void startWorkflow() {
        if (this.status != WorkflowStatus.DRAFT) {
            throw new WorkflowCannotRunException(String.format("Workflow with id %s is not in DRAFT status", this.id));
        }
        this.status = WorkflowStatus.RUNNING;
        this.updatedAt = Instant.now();
    }
}
