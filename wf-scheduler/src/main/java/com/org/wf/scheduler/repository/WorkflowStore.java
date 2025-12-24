package com.org.wf.scheduler.repository;

import com.org.wf.scheduler.domain.TaskNode;
import com.org.wf.scheduler.domain.TaskState;
import com.org.wf.scheduler.domain.WorkflowState;
import com.org.wf.scheduler.domain.WorkflowStatus;
import com.org.wf.scheduler.kafka.events.TaskAdded;
import com.org.wf.scheduler.kafka.events.TaskScheduled;
import com.org.wf.scheduler.kafka.producer.SchedulerEventProducer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Repository
public class WorkflowStore {

    SchedulerEventProducer producer;

    Map<UUID, WorkflowState> store = new ConcurrentHashMap<>();

    public void workflowCreated(UUID workflowId) {
        store.putIfAbsent(workflowId, new WorkflowState(workflowId, WorkflowStatus.CREATED, new HashMap<>()));
    }

    public void taskAdded(TaskAdded event) {
        if (!isStoreContainsWorkflow(event.workflowId())) {
            workflowCreated(event.workflowId());
        }

        WorkflowState state = store.get(event.workflowId());
        state.getTasks().put(event.taskId(), new TaskNode(event.taskId(), event.dependsOn(), TaskState.NEW));
    }

    public void workflowStarted(UUID workflowId) {
        if (isStoreContainsWorkflow(workflowId)) {
            WorkflowState state = store.get(workflowId);
            state.setStatus(WorkflowStatus.STARTED);
            state.getTasks().values().forEach(node -> {
                if(node.getDependsOn().isEmpty() && node.getState() == TaskState.NEW) {
                    producer.scheduleTask(new TaskScheduled(workflowId, node.getTaskId(), Instant.now(), 1));
                    node.setState(TaskState.SCHEDULED);
                }
            });
        }
    }

    public boolean isStoreContainsWorkflow(UUID workflowId) {
        return store.containsKey(workflowId);
    }
}
