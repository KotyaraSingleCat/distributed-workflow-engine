package com.org.wf.worker.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.org.wf.worker.kafka.events.EventEnvelope;
import com.org.wf.worker.kafka.events.TaskScheduled;
import com.org.wf.worker.runner.TaskWorker;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorkerEventConsumer {

    ObjectMapper objectMapper;

    TaskWorker worker;

    @KafkaListener(
            topics = "task.events",
            groupId = "wf-worker"
    )
    public void processEvent(String message) {
        try {
            EventEnvelope event = objectMapper.readValue(message, EventEnvelope.class);
            TaskScheduled taskScheduled = objectMapper.treeToValue(event.event(), TaskScheduled.class);
            log.info("Task scheduled! workflowId: {}, taskId: {}, scheduledAt: {}", taskScheduled.workflowId(), taskScheduled.taskId(), taskScheduled.scheduledAt());
            worker.startTask(taskScheduled);
        } catch (JsonProcessingException e) {
            log.warn("Cannot deserialize JSON. This not WorkflowCreated event.");
        }
    }
}
