package com.org.wf.scheduler.kafka.producer;

import com.org.wf.scheduler.kafka.events.TaskScheduled;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SchedulerEventProducer {

    KafkaTemplate<String, Object> kafkaTemplate;

    public void scheduleTask(TaskScheduled event) {
        kafkaTemplate.send("task.events", event.workflowId().toString(), event);
    }
}
