package com.org.wf.api.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.api.domain.TaskStatus;
import com.org.wf.api.kafka.events.EventEnvelope;
import com.org.wf.api.kafka.events.task.TaskCompleted;
import com.org.wf.api.kafka.events.task.TaskFailed;
import com.org.wf.api.kafka.events.task.TaskStarted;
import com.org.wf.api.service.EventService;
import com.org.wf.api.service.ExecutionService;
import com.org.wf.api.service.WorkflowService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorkflowEventConsumer {

    ObjectMapper objectMapper;

    WorkflowService workflowService;

    ExecutionService executionService;

    EventService eventService;

    @KafkaListener(
            topics = "task.status.events",
            groupId = "wf-api"
    )
    public void processEvent(String message) {
        try {
            EventEnvelope event = objectMapper.readValue(message, EventEnvelope.class);
            switch (event.eventType()) {
                case "TaskStarted" -> {
                    TaskStarted task = objectMapper.treeToValue(event.event(), TaskStarted.class);
                    if(checkIfEventProcessed(event, task.workflowId(), task.taskId())) {
                        onTaskStarted(task);
                    }
                }
                case "TaskCompleted" -> {
                    TaskCompleted task = objectMapper.treeToValue(event.event(), TaskCompleted.class);
                    if(checkIfEventProcessed(event, task.workflowId(), task.taskId())) {
                        onTaskCompleted(task);
                    }
                }
                case "TaskFailed" -> {
                    TaskFailed task = objectMapper.treeToValue(event.event(), TaskFailed.class);
                    if(checkIfEventProcessed(event, task.workflowId(), task.taskId())) {
                        onTaskFailed(task);
                    }
                }
            }
        } catch (JsonProcessingException e) {
            log.warn("Cannot deserialize JSON. This not task.status.events type event.");
        }
    }

    private void onTaskStarted(TaskStarted task) {
        executionService.startTask(task);
        workflowService.updateTaskStatus(task.workflowId(), task.taskId(), TaskStatus.RUNNING);
    }

    private void onTaskCompleted(TaskCompleted task) {
        executionService.finishTask(task);
        workflowService.updateTaskStatus(task.workflowId(), task.taskId(), TaskStatus.COMPLETED);
    }

    private void onTaskFailed(TaskFailed task) {
        executionService.finishTask(task);
        workflowService.updateTaskStatus(task.workflowId(), task.taskId(), TaskStatus.FAILED);
    }

    private boolean checkIfEventProcessed(EventEnvelope event, UUID workflowId, UUID taskId) {
        return !eventService.isEventProcessed(event, workflowId, taskId);
    }
}
