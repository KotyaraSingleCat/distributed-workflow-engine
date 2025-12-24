package com.org.wf.scheduler.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.scheduler.kafka.events.TaskAdded;
import com.org.wf.scheduler.kafka.events.WorkflowCreated;
import com.org.wf.scheduler.kafka.events.WorkflowStarted;
import com.org.wf.scheduler.repository.WorkflowStore;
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
public class SchedulerEventConsumer {

    ObjectMapper objectMapper;

    WorkflowStore store;

    @KafkaListener(
            topics = "workflow.events",
            groupId = "wf-scheduler"
    )
    public void onWorkflowCreation(String message) {
        try {
            log.info("Event onWorkflowCreation published! {}", message);
            WorkflowCreated event = objectMapper.readValue(message, WorkflowCreated.class);
            store.workflowCreated(event.workflowId());
        } catch (JsonProcessingException e) {
            log.warn("Cannot deserialize JSON. This not WorkflowCreated event.");
        }
    }

    @KafkaListener(
            topics = "workflow.events",
            groupId = "wf-scheduler"
    )
    public void onTaskCreation(String message) {
        try {
            log.info("Event onTaskCreation published! {}", message);
            TaskAdded event = objectMapper.readValue(message, TaskAdded.class);
            store.taskAdded(event);
        } catch (JsonProcessingException e) {
            log.warn("Cannot deserialize JSON. This not TaskCreated event.");
        }
    }
}
