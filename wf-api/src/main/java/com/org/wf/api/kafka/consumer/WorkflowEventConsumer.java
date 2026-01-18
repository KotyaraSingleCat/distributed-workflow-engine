package com.org.wf.api.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.api.kafka.events.EventEnvelope;
import com.org.wf.api.kafka.events.TaskCompleted;
import com.org.wf.api.kafka.events.TaskFailed;
import com.org.wf.api.kafka.events.TaskStarted;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorkflowEventConsumer {

    ObjectMapper objectMapper;

    @KafkaListener(
            topics = "task.status.events",
            groupId = "wf-api"
    )
    public void processEvent(String message) {
        try {
            EventEnvelope event = objectMapper.readValue(message, EventEnvelope.class);
            switch (event.eventType()) {
                case "TaskStarted" -> onTaskStarted(objectMapper.treeToValue(event.event(), TaskStarted.class));
                case "TaskCompleted" -> onTaskCompleted(objectMapper.treeToValue(event.event(), TaskCompleted.class));
                case "TaskFailed" -> onTaskFailed(objectMapper.treeToValue(event.event(), TaskFailed.class));
            }
        } catch (JsonProcessingException e) {
            log.warn("Cannot deserialize JSON. This not task.status.events type event.");
        }
    }

    public void onTaskStarted(TaskStarted task) {

    }

    public void onTaskCompleted(TaskCompleted task) {

    }

    public void onTaskFailed(TaskFailed task) {

    }
}
