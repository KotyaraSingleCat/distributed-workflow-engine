package com.org.wf.worker.runner;

import com.org.wf.worker.client.WfApiClient;
import com.org.wf.worker.domain.TaskDto;
import com.org.wf.worker.kafka.events.TaskCompleted;
import com.org.wf.worker.kafka.events.TaskFailed;
import com.org.wf.worker.kafka.events.TaskScheduled;
import com.org.wf.worker.kafka.events.TaskStarted;
import com.org.wf.worker.kafka.producer.WorkerEventProducer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TaskWorker {

    static Semaphore SEMAPHORE = new Semaphore(50);

    WorkerEventProducer producer;

    WfApiClient client;

    public void startTask(TaskScheduled taskScheduled) {
        Thread.startVirtualThread(() -> {
            try {
                SEMAPHORE.acquire();
                publishStartEvent(
                        taskScheduled.workflowId(),
                        taskScheduled.taskId(),
                        Thread.currentThread().threadId()
                );
                TaskDto dto = client.getTask(taskScheduled.workflowId(), taskScheduled.taskId());
                log.info("type: {}, payload: {}", dto.type(), dto.payload());
                Thread.sleep(800);
                publishCompletedEvent(
                        taskScheduled.workflowId(),
                        taskScheduled.taskId(),
                        Thread.currentThread().threadId()
                );
            } catch (InterruptedException e) {
                log.error("InterruptedException: ", e);
                throw new RuntimeException(e);
            } finally {
                SEMAPHORE.release();
            }
        });
    }

    private void publishStartEvent(UUID workflowId, UUID taskId, long workerId) {
        producer.startTask(new TaskStarted(workflowId, taskId, workerId, Instant.now()));
    }

    private void publishCompletedEvent(UUID workflowId, UUID taskId, long workerId) {
        producer.completeTask(new TaskCompleted(workflowId, taskId, workerId, Instant.now(), "Done"));
    }

    private void publishFailedEvent(UUID workflowId, UUID taskId, long workerId) {
        producer.failTask(new TaskFailed(workflowId, taskId, workerId, Instant.now(), "Error", "404"));
    }
}
