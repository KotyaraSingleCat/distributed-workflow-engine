package com.org.wf.api.kafka.events.task;

import com.org.wf.api.kafka.events.ExecutionResult;
import com.org.wf.api.kafka.events.TaskFinished;

import java.time.Instant;
import java.util.UUID;

public record TaskCompleted(
        UUID workflowId,
        UUID taskId,
        long workerId,
        Instant finishedAt,
        String result
) implements TaskFinished {

    @Override
    public ExecutionResult status() {
        return ExecutionResult.SUCCESS;
    }
}
