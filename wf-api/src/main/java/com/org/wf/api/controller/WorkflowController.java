package com.org.wf.api.controller;

import com.org.wf.api.dto.CreateTaskRequest;
import com.org.wf.api.dto.CreateWorkflowRequest;
import com.org.wf.api.dto.TaskDto;
import com.org.wf.api.dto.WorkflowDto;
import com.org.wf.api.service.WorkflowService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
public class WorkflowController implements WorkflowApi{

    WorkflowService service;

    @Override
    public ResponseEntity<WorkflowDto> createWorkflow(CreateWorkflowRequest request) {
        WorkflowDto result = service.createWorkflow(request);
        return ResponseEntity.status(201).body(result);
    }

    @Override
    public WorkflowDto getWorkflow(UUID workflowId) {
        return service.getWorkflow(workflowId);
    }

    @Override
    public ResponseEntity<WorkflowDto> createTask(
            UUID workflowId,
            CreateTaskRequest request
    ) {
        WorkflowDto result = service.createTask(workflowId, request);
        return ResponseEntity.status(201).body(result);
    }

    @Override
    public WorkflowDto runWorkflow(UUID workflowId) {
        return service.runWorkflow(workflowId);
    }

    @Override
    public TaskDto getTask(UUID workflowId, UUID taskId) {
        return service.getTask(workflowId, taskId);
    }
}
