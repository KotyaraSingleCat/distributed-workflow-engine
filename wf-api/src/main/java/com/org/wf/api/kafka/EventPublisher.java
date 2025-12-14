package com.org.wf.api.kafka;

import com.org.wf.api.kafka.events.TaskAdded;
import com.org.wf.api.kafka.events.WorkflowCreated;
import com.org.wf.api.kafka.events.WorkflowStarted;

public interface EventPublisher {

    void createWorkflow(WorkflowCreated event);

    void createTask(TaskAdded event);

    void runWorkflow(WorkflowStarted event);
}
