package com.org.wf.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "processed_events")
public class ProcessedEventsEntity {

    @Id
    @Column(name = "event_id", nullable = false, updatable = false)
    UUID eventId;

    @Column(name = "event_type", nullable = false)
    String eventType;

    @Column(name = "workflow_id")
    UUID workflowId;

    @Column(name = "task_id")
    UUID taskId;

    @Column(name = "processed_at")
    Instant processedAt;
}
