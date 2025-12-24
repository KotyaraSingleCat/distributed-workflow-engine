package com.org.wf.scheduler.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.scheduler.kafka.events.EventEnvelope;
import com.org.wf.scheduler.kafka.events.TaskAdded;
import com.org.wf.scheduler.kafka.events.WorkflowCreated;
import com.org.wf.scheduler.kafka.events.WorkflowStarted;
import com.org.wf.scheduler.repository.WorkflowStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class SchedulerEventConsumerTest {

    @Mock
    ObjectMapper objectMapper;

    @Mock
    WorkflowStore store;

    SchedulerEventConsumer consumer;

    @BeforeEach
    void setUp() {
        this.consumer = new SchedulerEventConsumer(objectMapper, store);
    }

    @Test
    void processEvent_onWorkflowCreation() throws JsonProcessingException {
        UUID workflowId = UUID.randomUUID();

        JsonNode payload = new ObjectMapper().readTree("""
        {
          "workflowId": "%s",
          "name": "Test",
          "timestamp": "2023-03-22T12:00:00Z"
        }
    """.formatted(workflowId));

        EventEnvelope envelope = new EventEnvelope(
                UUID.randomUUID(),
                "WorkflowCreated",
                1,
                Instant.now(),
                payload
        );

        WorkflowCreated event = new WorkflowCreated(
                workflowId,
                "Test",
                Instant.parse("2023-03-22T12:00:00Z")
        );

        when(objectMapper.readValue(anyString(), eq(EventEnvelope.class)))
                .thenReturn(envelope);

        when(objectMapper.treeToValue(payload, WorkflowCreated.class))
                .thenReturn(event);

        assertDoesNotThrow(() -> consumer.processEvent("any json"));

        verify(store).workflowCreated(workflowId);
    }

    @Test
    void processEvent_onTaskAdded() throws JsonProcessingException {

        UUID workflowId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();

        JsonNode payload = new ObjectMapper().readTree("""
                {
                    "workflowId": "%s",
                    "taskId": "%s",
                    "type": "HTTP",
                    "dependsOn": [],
                    "timestamp": "2023-03-22T12:01:00Z"
                }
                """.formatted(workflowId, taskId));

        EventEnvelope envelope = new EventEnvelope(
                UUID.randomUUID(),
                "TaskCreated",
                1,
                Instant.now(),
                payload
        );

        TaskAdded event = new TaskAdded(
                workflowId,
                taskId,
                "HTTP",
                List.of(),
                Instant.parse("2023-03-22T12:01:00Z")
        );

        when(objectMapper.readValue(anyString(), eq(EventEnvelope.class))).thenReturn(envelope);

        when(objectMapper.treeToValue(payload, TaskAdded.class)).thenReturn(event);

        assertDoesNotThrow(() -> consumer.processEvent("any json"));

        verify(store).taskAdded(event);

    }

    @Test
    void processEvent_onWorkflowStarted() throws JsonProcessingException {

        UUID workflowId = UUID.randomUUID();

        JsonNode payload = new ObjectMapper().readTree("""
                {
                    "workflowId": "%s",
                    "timestamp": "2023-03-22T12:02:00Z"
                }
                """.formatted(workflowId));

        EventEnvelope envelope = new EventEnvelope(
                UUID.randomUUID(),
                "WorkflowStarted",
                1,
                Instant.now(),
                payload
        );

        WorkflowStarted event = new WorkflowStarted(
                workflowId,
                Instant.parse("2023-03-22T12:00:00Z")
        );

        when(objectMapper.readValue(anyString(), eq(EventEnvelope.class))).thenReturn(envelope);

        when(objectMapper.treeToValue(payload, WorkflowStarted.class)).thenReturn(event);

        assertDoesNotThrow(() -> consumer.processEvent("any json"));

        verify(store).workflowStarted(workflowId);
    }

    @Test
    void processEvent_onUnknownEvent() throws JsonProcessingException {
        JsonNode payload = new ObjectMapper().readTree("{}");

        EventEnvelope envelope = new EventEnvelope(
                UUID.randomUUID(),
                "UnknownEvent",
                1,
                Instant.now(),
                payload
        );

        when(objectMapper.readValue(anyString(), eq(EventEnvelope.class))).thenReturn(envelope);

        consumer.processEvent("any json");

    }

    @Test
    void processEvent_brokenJson() throws JsonProcessingException {
        when(objectMapper.readValue(anyString(), eq(EventEnvelope.class)))
                .thenThrow(new JsonProcessingException("broken json") {});

        assertDoesNotThrow(() -> consumer.processEvent("broken json"));

        verifyNoInteractions(store);

    }
}