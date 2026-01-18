package com.org.wf.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.TaskStatus;
import com.org.wf.api.domain.Workflow;
import com.org.wf.api.domain.WorkflowStatus;
import com.org.wf.api.dto.CreateTaskRequest;
import com.org.wf.api.dto.CreateWorkflowRequest;
import com.org.wf.api.dto.TaskDto;
import com.org.wf.api.dto.WorkflowDto;
import com.org.wf.api.entity.WorkflowEntity;
import com.org.wf.api.exception.WorkflowCannotRunException;
import com.org.wf.api.exception.WorkflowNotFoundException;
import com.org.wf.api.mapper.TaskMapper;
import com.org.wf.api.mapper.TaskMapperImpl;
import com.org.wf.api.mapper.WorkflowMapper;
import com.org.wf.api.repository.TaskRepository;
import com.org.wf.api.repository.WorkflowRepository;
import com.org.wf.api.repository.inmemory.InMemoryTaskRepository;
import com.org.wf.api.repository.inmemory.InMemoryWorkflowRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

public class WorkflowServiceTest {

    private WorkflowService service;
    private WorkflowRepository workflowRepository;
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        workflowRepository = new InMemoryWorkflowRepository();
        taskRepository = new InMemoryTaskRepository();
        WorkflowMapper mapper = new FakeWorkflowMapper();
        TaskMapper taskMapper = new TaskMapperImpl();
        DagValidator dagValidator = mock(DagValidator.class);
        ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

        service = new WorkflowService(workflowRepository, taskRepository, mapper, dagValidator, publisher, taskMapper);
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

        @Override
        public Workflow toDomain(WorkflowEntity entity) {
            return null;
        }

        @Override
        public WorkflowEntity toEntity(Workflow workflow) {
            return null;
        }

        @Override
        public void updateEntity(Workflow src, WorkflowEntity dst) {}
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
    void createTask() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode payload = mapper.readTree("\"payload\"");
        CreateWorkflowRequest request = new CreateWorkflowRequest("test");
        WorkflowDto newWorkflow = service.createWorkflow(request);
        newWorkflow = service.createTask(newWorkflow.id(), new CreateTaskRequest("Json scripts", List.of(), payload));
        assertEquals(1, newWorkflow.tasks().size());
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
    void workflowNotFound() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode payload = mapper.readTree("\"payload\"");
        assertThrows(WorkflowNotFoundException.class, () -> service.runWorkflow(UUID.randomUUID()));
        assertThrows(WorkflowNotFoundException.class, () -> service.createTask(UUID.randomUUID(), new CreateTaskRequest("Json scripts", List.of(), payload)));
        assertThrows(WorkflowNotFoundException.class, () -> service.getWorkflow(UUID.randomUUID()));
    }

    @Test
    void workflowCannotRun() {
        CreateWorkflowRequest request = new CreateWorkflowRequest("test");
        WorkflowDto newWorkflow = service.createWorkflow(request);
        service.runWorkflow(newWorkflow.id());
        assertThrows(WorkflowCannotRunException.class, () -> service.runWorkflow(newWorkflow.id()));
    }

    void createTask_shouldValidateDag() {

    }

    void createTask_cycle_shouldThrowInvalidWorkflowStructureException() {

    }

    void runWorkflow_shouldPublishWorkflowStartedEvent() {

    }
}
