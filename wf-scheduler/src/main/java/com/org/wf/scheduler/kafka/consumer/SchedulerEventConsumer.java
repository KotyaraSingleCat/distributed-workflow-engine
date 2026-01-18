package com.org.wf.scheduler.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.scheduler.kafka.events.EventEnvelope;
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
    public void processEvent(String message) {
        try {
            log.info("Event onWorkflowCreation published! {}", message);
            EventEnvelope event = objectMapper.readValue(message, EventEnvelope.class);
            switch (event.eventType()) {
                case "WorkflowCreated" -> onWorkflowCreation(objectMapper.treeToValue(event.event(), WorkflowCreated.class));
                case "TaskCreated" -> onTaskAdded(objectMapper.treeToValue(event.event(), TaskAdded.class));
                case "WorkflowStarted" -> onWorkflowStarted(objectMapper.treeToValue(event.event(), WorkflowStarted.class));
            }
        } catch (JsonProcessingException e) {
            log.warn("Cannot deserialize JSON. This not workflow.events type event.");
        }
    }

    private void onWorkflowCreation(WorkflowCreated event) {
        store.workflowCreated(event.workflowId());
    }

    private void onTaskAdded(TaskAdded event) {
        store.taskAdded(event);
    }

    private void onWorkflowStarted(WorkflowStarted event) {
        store.workflowStarted(event.workflowId());
    }
}
