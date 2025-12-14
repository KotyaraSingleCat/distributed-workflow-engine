package com.org.wf.api.repository.dao;

import com.org.wf.api.domain.Task;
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
        return null;
    }

    @Override
    public List<Task> findByWorkflowId(UUID id) {
        return List.of();
    }

    @Override
    public Task findById(UUID id) {
        return null;
    }
}
