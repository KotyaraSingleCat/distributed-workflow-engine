package com.org.wf.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Embeddable
public class TaskDependencyId {

    @Column(name = "task_id")
    UUID taskId;

    @Column(name = "depends_on_task_id")
    UUID dependsOnTaskId;
}
