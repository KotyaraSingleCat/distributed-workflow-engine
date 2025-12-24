package com.org.wf.api.kafka.producer;

import com.org.wf.api.kafka.EventPublisher;
import com.org.wf.api.kafka.events.TaskAdded;
import com.org.wf.api.kafka.events.WorkflowCreated;
import com.org.wf.api.kafka.events.WorkflowStarted;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorkflowEventProducer implements EventPublisher {

    KafkaTemplate<String, Object> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void createWorkflow(WorkflowCreated event) {
        kafkaTemplate.send("workflow.events", event.workflowId().toString(), event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void createTask(TaskAdded event) {
        kafkaTemplate.send("workflow.events", event.workflowId().toString(), event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void runWorkflow(WorkflowStarted event) {
        kafkaTemplate.send("workflow.events", event.workflowId().toString(), event);
    }
}
