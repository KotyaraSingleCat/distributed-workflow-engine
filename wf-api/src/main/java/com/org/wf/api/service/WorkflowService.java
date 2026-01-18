package com.org.wf.api.service;

import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.Workflow;
import com.org.wf.api.dto.CreateTaskRequest;
import com.org.wf.api.dto.CreateWorkflowRequest;
import com.org.wf.api.dto.TaskDto;
import com.org.wf.api.dto.WorkflowDto;
import com.org.wf.api.exception.TaskNotFoundException;
import com.org.wf.api.exception.WorkflowNotFoundException;
import com.org.wf.api.kafka.events.TaskAdded;
import com.org.wf.api.kafka.events.WorkflowCreated;
import com.org.wf.api.kafka.events.WorkflowStarted;
import com.org.wf.api.mapper.TaskMapper;
import com.org.wf.api.mapper.WorkflowMapper;
import com.org.wf.api.repository.WorkflowRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class WorkflowService {

    WorkflowRepository workflowRepository;

    WorkflowMapper workflowMapper;

    DagValidator validator;

    ApplicationEventPublisher publisher;

    TaskMapper taskMapper;

    @Transactional
    public WorkflowDto createWorkflow(CreateWorkflowRequest request){
        Workflow workflow = workflowRepository.save(new Workflow(request.name()));
        publisher.publishEvent(new WorkflowCreated(
                workflow.getId(),
                workflow.getName(),
                Instant.now()
        ));
        return workflowMapper.toDto(workflow);
    }

    public WorkflowDto getWorkflow(UUID id){
        Workflow workflow = workflowRepository.findById(id);
        if (workflow == null) {
            throw new WorkflowNotFoundException(String.format("Workflow %s not found.", id));
        }
        return workflowMapper.toDto(workflow);
    }

    @Transactional
    public WorkflowDto createTask(UUID workflowId, CreateTaskRequest request) {
        Workflow workflow = workflowRepository.findById(workflowId);
        if (workflow == null) {
            throw new WorkflowNotFoundException(String.format("Workflow %s not found. Task cannot be create", workflowId));
        }
        Task task = new Task(workflowId, request.type(), request.dependencies(), request.payload());
        workflow.addTask(task);
        Workflow result = workflowRepository.save(workflow);
        publisher.publishEvent(new TaskAdded(
                workflowId,
                task.getId(),
                task.getType(),
                task.getDependencies(),
                Instant.now()
        ));
        return workflowMapper.toDto(result);
    }

    @Transactional
    public WorkflowDto runWorkflow(UUID workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId);
        if (workflow == null) {
            throw new WorkflowNotFoundException(String.format("Workflow %s not found. Task cannot be run", workflowId));
        }
        validator.validate(workflow);
        workflow.startWorkflow();
        Workflow result = workflowRepository.save(workflow);

        publisher.publishEvent(new WorkflowStarted(workflowId, Instant.now()));
        return workflowMapper.toDto(result);
    }

    public TaskDto getTask(UUID workflowId, UUID taskId){
        Workflow workflow = workflowRepository.findById(workflowId);
        if (workflow == null) {
            throw new WorkflowNotFoundException(String.format("Workflow %s not found.", workflowId));
        }
        Task task = workflow.getTasks()
                .stream()
                .filter(t -> taskId.equals(t.getId())).findFirst()
                .orElseThrow(() -> new TaskNotFoundException("Task %s not found.".formatted(taskId)));

        return taskMapper.toDto(task);
    }

    public void updateTaskStatus() {

    }
}
