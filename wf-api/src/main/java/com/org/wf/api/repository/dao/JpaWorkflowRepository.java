package com.org.wf.api.repository.dao;

import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.Workflow;
import com.org.wf.api.domain.WorkflowStatus;
import com.org.wf.api.entity.TaskEntity;
import com.org.wf.api.entity.WorkflowEntity;
import com.org.wf.api.exception.WorkflowNotFoundException;
import com.org.wf.api.mapper.TaskMapper;
import com.org.wf.api.mapper.WorkflowMapper;
import com.org.wf.api.repository.WorkflowRepository;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile("prod")
@Repository
public class JpaWorkflowRepository implements WorkflowRepository {

    CrudWorkflowRepository crudWorkflowRepository;

    WorkflowMapper workflowMapper;

    TaskMapper taskMapper;

    @Override
    public Workflow save(Workflow workflow) {
        if (workflow.getId() == null) {
            WorkflowEntity entity = workflowMapper.toEntity(workflow);
            WorkflowEntity saved = crudWorkflowRepository.save(entity);
            return workflowMapper.toDomain(saved);
        }

        WorkflowEntity entity = crudWorkflowRepository.findById(workflow.getId()).orElseThrow();
        workflowMapper.updateEntity(workflow, entity);
        for (Task task : workflow.getTasks()) {
            if (task.getId() == null) {
                entity.addTask(taskMapper.toEntity(task));
            }
        }

        return workflowMapper.toDomain(entity);
    }

    @Override
    public Workflow findById(UUID id) {
        WorkflowEntity entity = crudWorkflowRepository.findById(id).orElse(null);
        return workflowMapper.toDomain(entity);
    }

    @Override
    public List<Workflow> findAll() {
        List<WorkflowEntity> result = new ArrayList<>();
        crudWorkflowRepository.findAll().forEach(result::add);
        return result.stream().map(workflowMapper::toDomain).toList();
    }

    @Override
    public void updateWorkflowStatus(UUID id, WorkflowStatus status) {
        crudWorkflowRepository.updateTaskStatus(id, status.name());
    }

    @Override
    public boolean existsNotCompletedTasks(UUID id) {
        return crudWorkflowRepository.existsNotCompletedTasks(id);
    }
}
