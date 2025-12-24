package com.org.wf.scheduler.repository;

import com.org.wf.scheduler.kafka.events.TaskAdded;
import com.org.wf.scheduler.kafka.events.WorkflowCreated;
import com.org.wf.scheduler.kafka.producer.SchedulerEventProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkflowStoreTest {

    @Mock
    private SchedulerEventProducer producer;

    private WorkflowStore store;

    @BeforeEach
    void setUp() {
        this.store = new WorkflowStore(producer);
    }

    @Test
    void workflowCreated() {
        WorkflowCreated created = new WorkflowCreated(UUID.randomUUID(), "Scheduled Test", Instant.now());
        store.workflowCreated(created.workflowId());
        assertTrue(store.isStoreContainsWorkflow(created.workflowId()));
    }

    @Test
    void taskAdded_withoutExistedWorkflow() {
        UUID workflowId = UUID.randomUUID();
        TaskAdded event = new TaskAdded(workflowId, UUID.randomUUID(), "test", List.of(), Instant.now());
        store.taskAdded(event);
        assertTrue(store.isStoreContainsWorkflow(workflowId));
    }

    @Test
    void taskAdded_withExistedWorkflow() {
        WorkflowCreated created = new WorkflowCreated(UUID.randomUUID(), "Scheduled Test", Instant.now());
        TaskAdded event = new TaskAdded(created.workflowId(), UUID.randomUUID(), "test", List.of(), Instant.now());
        store.workflowCreated(created.workflowId());
        store.taskAdded(event);
        assertTrue(store.isStoreContainsWorkflow(created.workflowId()));
    }

    @Test
    void workflowStarted() {
        UUID wfId = UUID.randomUUID();

        store.workflowCreated(wfId);

        UUID rootTaskId = UUID.randomUUID();
        store.taskAdded(new TaskAdded(
                wfId,
                rootTaskId,
                "http",
                List.of(),
                Instant.now()
        ));

        UUID childTaskId = UUID.randomUUID();
        store.taskAdded(new TaskAdded(
                wfId,
                childTaskId,
                "sql",
                List.of(rootTaskId),
                Instant.now()
        ));

        store.workflowStarted(wfId);

        verify(producer, times(1)).scheduleTask(argThat(ts ->
                ts.workflowId().equals(wfId)
                        && ts.taskId().equals(rootTaskId)
                        && ts.attempt() == 1
        ));

        verify(producer, never()).scheduleTask(argThat(ts ->
                ts.taskId().equals(childTaskId)
        ));
    }

    @Test
    void workflowStarted_twice_doesNotScheduleAgain() {
        UUID wfId = UUID.randomUUID();

        store.workflowCreated(wfId);
        UUID rootTaskId = UUID.randomUUID();
        store.taskAdded(new TaskAdded(wfId, rootTaskId, "http", List.of(), Instant.now()));

        store.workflowStarted(wfId);

        store.workflowStarted(wfId);

        verify(producer, times(1)).scheduleTask(argThat(ts ->
                ts.workflowId().equals(wfId)
                        && ts.taskId().equals(rootTaskId)
                        && ts.attempt() == 1
        ));
        verifyNoMoreInteractions(producer);
    }
}