package com.org.wf.api.service;

import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.Workflow;
import com.org.wf.api.exception.InvalidWorkflowStructureException;
import com.org.wf.api.mapper.TaskMapper;
import com.org.wf.api.repository.TaskRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DagValidator {

    public void validate(Workflow workflow) {
        List<Task> tasks = workflow.getTasks();
        if (tasks == null) return;

        Map<UUID, Task> byId = new HashMap<>();
        for (Task t : tasks) {
            if (t == null) continue;
            if (t.getId() == null) {
                throw new InvalidWorkflowStructureException("Task id is null");
            }
            byId.put(t.getId(), t);
        }

        Set<UUID> visited = new HashSet<>();
        Set<UUID> inPath = new HashSet<>();

        for (UUID id : byId.keySet()) {
            if (!visited.contains(id)) {
                dfs(id, byId, visited, inPath);
            }
        }
    }

    private void dfs(UUID taskId,
                     Map<UUID, Task> byId,
                     Set<UUID> visited,
                     Set<UUID> inPath) {

        if (inPath.contains(taskId)) {
            throw new InvalidWorkflowStructureException("Cyclic dependency detected at task " + taskId);
        }
        if (visited.contains(taskId)) return;

        inPath.add(taskId);

        Task task = byId.get(taskId);
        List<UUID> deps = task.getDependencies();
        if (deps != null) {
            for (UUID depId : deps) {
                if (depId == null) {
                    throw new InvalidWorkflowStructureException("Dependency id is null for task " + taskId);
                }
                Task depTask = byId.get(depId);
                if (depTask == null) {
                    throw new InvalidWorkflowStructureException(
                            "Dependency task " + depId + " not found inside workflow (referenced by " + taskId + ")"
                    );
                }
                dfs(depId, byId, visited, inPath);
            }
        }

        inPath.remove(taskId);
        visited.add(taskId);
    }
}
