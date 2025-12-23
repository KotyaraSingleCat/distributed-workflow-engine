package com.org.wf.api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "task_dependencies")
public class TaskDependencyEntity {

    @EmbeddedId
    TaskDependencyId id = new TaskDependencyId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("taskId")
    @JoinColumn(name = "task_id", nullable = false)
    TaskEntity task;
}
