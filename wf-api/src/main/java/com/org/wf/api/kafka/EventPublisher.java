package com.org.wf.api.kafka;

import com.org.wf.api.kafka.events.task.TaskAdded;
import com.org.wf.api.kafka.events.workflow.WorkflowCreated;
import com.org.wf.api.kafka.events.workflow.WorkflowStarted;

public interface EventPublisher {

    void createWorkflow(WorkflowCreated event);

    void createTask(TaskAdded event);

    void runWorkflow(WorkflowStarted event);
}
