package com.org.wf.api.service;

import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.TaskStatus;
import com.org.wf.api.domain.Workflow;
import com.org.wf.api.domain.WorkflowStatus;
import com.org.wf.api.dto.CreateTaskRequest;
import com.org.wf.api.dto.CreateWorkflowRequest;
import com.org.wf.api.dto.TaskDto;
import com.org.wf.api.dto.WorkflowDto;
import com.org.wf.api.exception.WorkflowCannotRunException;
import com.org.wf.api.exception.WorkflowNotFoundException;
import com.org.wf.api.mapper.WorkflowMapper;
import com.org.wf.api.repository.TaskRepository;
import com.org.wf.api.repository.WorkflowRepository;
import com.org.wf.api.repository.inmemory.InMemoryTaskRepository;
import com.org.wf.api.repository.inmemory.InMemoryWorkflowRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class WorkflowServiceTest {

    private WorkflowService service;
    private WorkflowRepository workflowRepository;
    private TaskRepository taskRepository;
    private WorkflowMapper mapper;

    @BeforeEach
    void setUp() {
        workflowRepository = new InMemoryWorkflowRepository();
        taskRepository = new InMemoryTaskRepository();
        mapper = new FakeWorkflowMapper();

        service = new WorkflowService(workflowRepository, taskRepository, mapper);
    }

    static class FakeWorkflowMapper implements WorkflowMapper {

        @Override
        public WorkflowDto toDto(Workflow wf) {
            return new WorkflowDto(
                    wf.getId(),
                    wf.getName(),
                    wf.getStatus() == null ? null : wf.getStatus().name(),
                    wf.getTasks() == null ? List.of()
                            : wf.getTasks().stream().map(t -> new TaskDto(
                            t.getId(),
                            t.getWorkflowId(),
                            t.getType(),
                            t.getStatus() == null ? null : t.getStatus().name(),
                            t.getDependencies() == null ? List.of() : t.getDependencies(),
                            t.getPayload()
                    )).toList(),
                    wf.getCreatedAt(),
                    wf.getUpdatedAt()
            );
        }

        @Override
        public Workflow toDomain(WorkflowDto dto) {
            Workflow wf = new Workflow();
            wf.setId(dto.id());
            wf.setName(dto.name());
            wf.setStatus(dto.status() == null ? null : WorkflowStatus.valueOf(dto.status()));

            List<Task> tasks = dto.tasks() == null ? List.of()
                    : dto.tasks().stream().map(t -> {
                Task task = new Task();
                task.setId(t.id());
                task.setWorkflowId(t.workflowId());
                task.setType(t.type());
                task.setStatus(t.status() == null ? null : TaskStatus.valueOf(t.status()));
                task.setDependencies(t.dependencies());
                task.setPayload(t.payload());
                return task;
            }).toList();

            wf.setTasks(tasks);
            wf.setCreatedAt(dto.createdAt());
            wf.setUpdatedAt(dto.updatedAt());
            return wf;
        }
    }


    @Test
    void createWorkflow() {
        CreateWorkflowRequest request = new CreateWorkflowRequest("test");
        WorkflowDto result = service.createWorkflow(request);
        Workflow wf = workflowRepository.findById(result.id());
        assertEquals(request.name(), wf.getName());
    }

    @Test
    void getWorkflow() {
        CreateWorkflowRequest request = new CreateWorkflowRequest("test");
        WorkflowDto newWorkflow = service.createWorkflow(request);
        WorkflowDto result = service.getWorkflow(newWorkflow.id());
        assertEquals(newWorkflow.name(), result.name());
        assertEquals(newWorkflow.id(), result.id());
    }

    @Test
    void createTask() {
        CreateWorkflowRequest request = new CreateWorkflowRequest("test");
        WorkflowDto newWorkflow = service.createWorkflow(request);
        service.createTask(newWorkflow.id(), new CreateTaskRequest("Json scripts", List.of(), "payload"));
        List<Task> tasks = taskRepository.findByWorkflowId(newWorkflow.id());
        assertEquals(1, tasks.size());
    }

    @Test
    void runWorkflow() {
        CreateWorkflowRequest request = new CreateWorkflowRequest("test");
        WorkflowDto newWorkflow = service.createWorkflow(request);
        service.runWorkflow(newWorkflow.id());
        Workflow wf = workflowRepository.findById(newWorkflow.id());
        assertEquals(WorkflowStatus.RUNNING, wf.getStatus());
    }

    @Test
    void workflowNotFound() {
        assertThrows(WorkflowNotFoundException.class, () -> service.runWorkflow(UUID.randomUUID()));
        assertThrows(WorkflowNotFoundException.class, () -> service.createTask(UUID.randomUUID(), new CreateTaskRequest("Json scripts", List.of(), "payload")));
        assertThrows(WorkflowNotFoundException.class, () -> service.getWorkflow(UUID.randomUUID()));
    }

    @Test
    void workflowCannotRun() {
        CreateWorkflowRequest request = new CreateWorkflowRequest("test");
        WorkflowDto newWorkflow = service.createWorkflow(request);
        service.runWorkflow(newWorkflow.id());
        assertThrows(WorkflowCannotRunException.class, () -> service.runWorkflow(newWorkflow.id()));
    }
}
