package com.org.wf.api.repository.inmemory;

import com.org.wf.api.domain.TaskStatus;
import com.org.wf.api.domain.Workflow;
import com.org.wf.api.domain.WorkflowStatus;
import com.org.wf.api.repository.WorkflowRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Profile("dev")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Repository
public class InMemoryWorkflowRepository implements WorkflowRepository {

    ConcurrentHashMap<UUID, Workflow> workflows = new ConcurrentHashMap<>();

    @Override
    public Workflow save(Workflow workflow) {
        var id = generateId();
        workflow.setId(id);
        workflows.put(id, workflow);
        return workflows.get(id);
    }

    @Override
    public Workflow findById(UUID id) {
        return workflows.get(id);
    }

    @Override
    public List<Workflow> findAll() {
        return workflows.values().stream().toList();
    }

    @Override
    public void updateWorkflowStatus(UUID id, WorkflowStatus status) {
        workflows.get(id).setStatus(status);
    }

    @Override
    public boolean existsNotCompletedTasks(UUID id) {
        return workflows.get(id).getTasks().stream().allMatch(t -> t.getStatus().equals(TaskStatus.COMPLETED));
    }

    private UUID generateId() {
        return UUID.randomUUID();
    }
}
