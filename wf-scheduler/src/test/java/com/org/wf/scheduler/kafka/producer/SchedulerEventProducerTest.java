package com.org.wf.scheduler.kafka.producer;

import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.scheduler.kafka.events.EventEnvelope;
import com.org.wf.scheduler.kafka.events.TaskScheduled;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class SchedulerEventProducerTest {

    @Mock
    KafkaTemplate<String, Object> kafkaTemplate;

    @Mock
    ObjectMapper mapper;

    SchedulerEventProducer producer;

    @BeforeEach
    void setUp() {
        producer = new SchedulerEventProducer(kafkaTemplate, mapper);
    }

    @Test
    void scheduleTask() {
        UUID workflowId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        producer.scheduleTask(new TaskScheduled(workflowId, taskId, Instant.now(), 1));
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);

        verify(mapper).valueToTree(any(TaskScheduled.class));

        verify(kafkaTemplate).send(
                eq("task.events"),
                eq(workflowId.toString()),
                captor.capture()
        );

        Object value = captor.getValue();
        assertInstanceOf(EventEnvelope.class, value);

        EventEnvelope envelope = (EventEnvelope) captor.getValue();

        assertEquals("TaskScheduled", envelope.eventType());
        assertEquals(1, envelope.eventVersion());
        assertNotNull(envelope.eventId());
        assertNotNull(envelope.occurredAt());
    }
}