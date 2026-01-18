package com.org.wf.api.controller;

import com.org.wf.api.dto.CreateTaskRequest;
import com.org.wf.api.dto.CreateWorkflowRequest;
import com.org.wf.api.dto.TaskDto;
import com.org.wf.api.dto.WorkflowDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Workflow API v1")
@RequestMapping("/v1/workflows")
public interface WorkflowApi {

    @Operation(
            summary = "Create a new workflow",
            description = "Creates a new workflow with the given name",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Workflow created successfully")
            }
    )
    @PostMapping
    ResponseEntity<WorkflowDto> createWorkflow(
            @Valid @RequestBody CreateWorkflowRequest request
    );

    @Operation(
            summary = "Get a workflow by id",
            description = "Get workflow by given workflow id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Workflow found"),
                    @ApiResponse(responseCode = "404", description = "Workflow not found")
            }
    )
    @GetMapping("/{workflowId}")
    WorkflowDto getWorkflow(@PathVariable UUID workflowId);

    @Operation(
            summary = "Create a new task for a workflow",
            description = "Creates a new task for a workflow with given workflow id",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Task created successfully"),
                    @ApiResponse(responseCode = "404", description = "Workflow not found. Task cannot be create")
            }
    )
    @PostMapping("/{workflowId}/tasks")
    ResponseEntity<WorkflowDto> createTask(
            @PathVariable UUID workflowId,
            @Valid @RequestBody CreateTaskRequest request
    );

    @Operation(
            summary = "Run a workflow",
            description = "Run workflow by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Workflow started successfully"),
                    @ApiResponse(responseCode = "404", description = "Workflow not found"),
                    @ApiResponse(responseCode = "409", description = "Workflow cannot be run. Status don't equal draft")
            }
    )
    @PostMapping("/{workflowId}/run")
    WorkflowDto runWorkflow(@PathVariable UUID workflowId);

    @Operation(
            summary = "Get a task by workflowId and taskId",
            description = "Get task by given workflow ans task ids",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Task found"),
                    @ApiResponse(responseCode = "404", description = "Task not found")
            }
    )
    @GetMapping("/{workflowId}/tasks/{taskId}")
    TaskDto getTask(
            @PathVariable UUID workflowId,
            @PathVariable UUID taskId
    );
}
