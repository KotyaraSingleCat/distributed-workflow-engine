package com.org.wf.scheduler.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.scheduler.kafka.events.EventEnvelope;
import com.org.wf.scheduler.kafka.events.TaskScheduled;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SchedulerEventProducer {

    KafkaTemplate<String, Object> kafkaTemplate;

    ObjectMapper mapper;

    public void scheduleTask(TaskScheduled event) {
        kafkaTemplate.send("task.events", event.workflowId().toString(), eventBuilder(event, "TaskScheduled"));
    }

    private EventEnvelope eventBuilder(Object event, String type) {
        return new EventEnvelope(UUID.randomUUID(), type, 1, Instant.now(), mapper.valueToTree(event));
    }
}
