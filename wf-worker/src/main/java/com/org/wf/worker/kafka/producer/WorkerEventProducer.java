package com.org.wf.worker.kafka.producer;

import com.org.wf.worker.kafka.events.EventEnvelope;
import com.org.wf.worker.kafka.events.TaskCompleted;
import com.org.wf.worker.kafka.events.TaskFailed;
import com.org.wf.worker.kafka.events.TaskStarted;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorkerEventProducer {

    KafkaTemplate<String, Object> kafkaTemplate;

    ObjectMapper mapper;

    public void startTask(TaskStarted event) {
        kafkaTemplate.send("task.status.events", event.workflowId().toString(), eventBuilder(event, "TaskStarted"));
    }

    public void completeTask(TaskCompleted event) {
        kafkaTemplate.send("task.status.events", event.workflowId().toString(), eventBuilder(event, "TaskCompleted"));
    }

    public void failTask(TaskFailed event) {
        kafkaTemplate.send("task.status.events", event.workflowId().toString(), eventBuilder(event, "TaskFailed"));
    }

    private Object eventBuilder(Object event, String type) {
        return new EventEnvelope(UUID.randomUUID(), type, 1, Instant.now(), mapper.valueToTree(event));
    }
}
