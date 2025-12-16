package com.org.wf.api.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.org.wf.api.mapper.Default;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Task {
    UUID id;
    UUID workflowId;
    String type;
    TaskStatus status;
    List<UUID> dependencies;
    JsonNode payload;

    public Task(UUID workflowId, String type, List<UUID> dependencies, JsonNode payload) {
        this.workflowId = workflowId;
        this.type = type;
        this.payload = payload;
        this.dependencies = dependencies;
        this.status = TaskStatus.PENDING;
    }

    @Default
    public Task(UUID id, UUID workflowId, String type, TaskStatus status, List<UUID> dependencies, JsonNode payload) {
        this.id = id;
        this.workflowId = workflowId;
        this.type = type;
        this.status = status;
        this.dependencies = dependencies;
        this.payload = payload;
    }
}
