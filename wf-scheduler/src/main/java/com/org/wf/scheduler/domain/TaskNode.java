package com.org.wf.scheduler.domain;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskNode {
    UUID taskId;
    List<UUID> dependsOn;
    TaskState state;
}
