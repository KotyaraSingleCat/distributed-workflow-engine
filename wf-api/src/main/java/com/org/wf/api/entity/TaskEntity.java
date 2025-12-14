package com.org.wf.api.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "tasks")
public class TaskEntity {

    @Id
    @Column(name = "id")
    UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "workflow_id", nullable = false)
    WorkflowEntity workflow;

    @Column(name = "type", nullable = false)
    String type;

    @Column(name = "status", nullable = false)
    String status;

    @ManyToMany
    @JoinTable(
            name = "task_dependencies",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "depends_on_task_id")
    )
    List<TaskEntity> dependencies = new ArrayList<>();

    @Column(name = "payload")
    String payload;
}
