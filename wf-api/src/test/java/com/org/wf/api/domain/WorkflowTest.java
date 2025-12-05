package com.org.wf.api.domain;

import com.org.wf.api.exception.WorkflowCannotRunException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WorkflowTest {

    Workflow wf;
    Task task;

    @BeforeEach
    void setUp() {
        wf = new Workflow("test");
        task = new Task(wf.getId(), "Json scripts", List.of(), "pay");
    }

    @Test
    void addTask_shouldAddTaskToWorkflow() {
        wf.addTask(task);

        assertEquals(1, wf.getTasks().size());
    }

    @Test
    void addTask_shouldRefreshUpdatedAt() {
        Instant time = wf.getUpdatedAt();
        wf.addTask(task);

        assertNotEquals(time, wf.getUpdatedAt());
    }

    @Test
    void startWorkflow_throwsExceptionWhenNotDraft() {
        wf.setStatus(WorkflowStatus.FAILED);

        assertThrows(
                WorkflowCannotRunException.class,
                wf::startWorkflow
        );
    }

    @Test
    void startWorkflow_shouldChangeStatusFromDraftToRunning() {
        wf.startWorkflow();
        assertEquals(WorkflowStatus.RUNNING, wf.getStatus());
    }
}