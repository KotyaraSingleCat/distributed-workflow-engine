package com.org.wf.api.repository.dao;

import com.org.wf.api.domain.Execution;
import com.org.wf.api.entity.ExecutionEntity;
import com.org.wf.api.mapper.ExecutionMapper;
import com.org.wf.api.repository.ExecutionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile("prod")
@Repository
public class JpaExecutionRepository implements ExecutionRepository {

    CrudExecutionRepository crudExecutionRepository;

    ExecutionMapper mapper;

    @Override
    public Execution save(Execution execution) {
        ExecutionEntity result = crudExecutionRepository.save(mapper.toEntity(execution));
        return mapper.toDomain(result);
    }

    @Override
    public Execution findById(UUID id) {
        ExecutionEntity result = crudExecutionRepository.findById(id).orElse(null);
        return mapper.toDomain(result);
    }

    @Override
    public Execution findByWorkflowIdAndTaskIdAndWorkerId(UUID workflowId, UUID taskId, long workerId) {
        ExecutionEntity e = crudExecutionRepository
                .findByWorkflowIdAndTaskIdAndWorkerId(workflowId, taskId, workerId)
                .orElse(null);
        return mapper.toDomain(e);
    }
}
