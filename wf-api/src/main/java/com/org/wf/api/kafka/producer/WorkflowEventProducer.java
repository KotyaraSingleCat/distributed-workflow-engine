package com.org.wf.api.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.api.kafka.EventPublisher;
import com.org.wf.api.kafka.events.EventEnvelope;
import com.org.wf.api.kafka.events.task.TaskAdded;
import com.org.wf.api.kafka.events.workflow.WorkflowCreated;
import com.org.wf.api.kafka.events.workflow.WorkflowStarted;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorkflowEventProducer implements EventPublisher {

    KafkaTemplate<String, Object> kafkaTemplate;

    ObjectMapper mapper;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void createWorkflow(WorkflowCreated event) {
        kafkaTemplate.send("workflow.events", event.workflowId().toString(), eventBuilder(event, "WorkflowCreated"));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void createTask(TaskAdded event) {
        kafkaTemplate.send("workflow.events", event.workflowId().toString(), eventBuilder(event, "TaskCreated"));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void runWorkflow(WorkflowStarted event) {
        kafkaTemplate.send("workflow.events", event.workflowId().toString(), eventBuilder(event, "WorkflowStarted"));
    }

    private EventEnvelope eventBuilder(Object event, String type) {
        return new EventEnvelope(UUID.randomUUID(), type, 1, Instant.now(), mapper.valueToTree(event));
    }
}
