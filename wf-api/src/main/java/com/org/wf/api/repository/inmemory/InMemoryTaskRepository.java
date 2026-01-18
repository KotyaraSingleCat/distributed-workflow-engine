package com.org.wf.api.repository.inmemory;

import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.TaskStatus;
import com.org.wf.api.repository.TaskRepository;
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
public class InMemoryTaskRepository implements TaskRepository {

    ConcurrentHashMap<UUID, Task> tasks = new ConcurrentHashMap<>();

    @Override
    public Task save(Task task) {
        var id = generateId();
        task.setId(id);
        tasks.put(id, task);
        return tasks.get(id);
    }

    @Override
    public List<Task> findByWorkflowId(UUID id) {
        return tasks.values().stream().filter(task -> task.getWorkflowId().equals(id)).toList();
    }

    @Override
    public Task findById(UUID id) {
        return tasks.get(id);
    }

    @Override
    public void updateStatus(UUID id, TaskStatus status) {
        tasks.get(id).setStatus(status);
    }

    private UUID generateId() {
        return UUID.randomUUID();
    }
}
