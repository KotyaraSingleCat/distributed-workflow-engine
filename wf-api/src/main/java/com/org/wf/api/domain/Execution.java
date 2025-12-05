package com.org.wf.api.domain;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Execution {
    UUID id;
    UUID workflowId;
    UUID taskId;
    Instant startedAt;
    Instant finishedAt;
    String status;
    String details;
}
