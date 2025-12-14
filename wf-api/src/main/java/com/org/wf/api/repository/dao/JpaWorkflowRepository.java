package com.org.wf.api.repository.dao;

import com.org.wf.api.domain.Workflow;
import com.org.wf.api.entity.WorkflowEntity;
import com.org.wf.api.exception.WorkflowNotFoundException;
import com.org.wf.api.mapper.WorkflowMapper;
import com.org.wf.api.repository.WorkflowRepository;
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

    WorkflowMapper mapper;

    @Override
    public Workflow save(Workflow workflow) {
        WorkflowEntity entity = crudWorkflowRepository.save(mapper.toEntity(workflow));
        return mapper.toDomain(entity);
    }

    @Override
    public Workflow findById(UUID id) {
        WorkflowEntity entity = crudWorkflowRepository.findById(id).orElse(null);
        return mapper.toDomain(entity);
    }

    @Override
    public List<Workflow> findAll() {
        List<WorkflowEntity> result = new ArrayList<>();
        crudWorkflowRepository.findAll().forEach(result::add);
        return result.stream().map(mapper::toDomain).toList();
    }
}
