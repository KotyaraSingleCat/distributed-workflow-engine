package com.org.wf.api.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "executions")
public class ExecutionEntity {

    @Id
    @Column(name = "id")
    UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "workflow_id", nullable = false)
    WorkflowEntity workflow;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    TaskEntity task;

    @Column(name = "started_at")
    Instant startTime;

    @Column(name = "finished_at")
    Instant endTime;

    @Column(name = "status", nullable = false)
    String status;

    @Column(name = "details")
    String details;
}
