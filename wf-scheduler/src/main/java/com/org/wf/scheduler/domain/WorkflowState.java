package com.org.wf.scheduler.domain;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkflowState {
    UUID workflowId;
    WorkflowStatus status;
    Map<UUID, TaskNode> tasks;
}
