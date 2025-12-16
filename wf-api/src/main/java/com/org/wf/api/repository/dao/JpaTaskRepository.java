package com.org.wf.api.repository.dao;

import com.org.wf.api.domain.Task;
import com.org.wf.api.entity.TaskEntity;
import com.org.wf.api.mapper.TaskMapper;
import com.org.wf.api.repository.TaskRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Profile("prod")
@Repository
public class JpaTaskRepository implements TaskRepository {

    CrudTaskRepository crudTaskRepository;

    TaskMapper mapper;

    @Override
    public Task save(Task task) {
        TaskEntity result = crudTaskRepository.save(mapper.toEntity(task));
        return mapper.toDomain(result);
    }

    @Override
    public List<Task> findByWorkflowId(UUID id) {
        List<TaskEntity> result = crudTaskRepository.findByWorkflowId(id);
        return result.stream().map(mapper::toDomain).toList();
    }

    @Override
    public Task findById(UUID id) {
        TaskEntity result = crudTaskRepository.findById(id).orElse(null);
        return mapper.toDomain(result);
    }
}
