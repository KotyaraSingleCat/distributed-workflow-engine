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

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DagValidator {

    TaskRepository taskRepository;

    public void validate(Workflow workflow) {

        Set<UUID> visited = new HashSet<>();
        Set<UUID> inPath = new HashSet<>();

        List<Task> tasks = workflow.getTasks();

        for (Task task : tasks) {
            if (task == null) continue;

            if (!visited.contains(task.getId())) {
                dfs(task, visited, inPath);
            }
        }
    }

    private void dfs(Task task, Set<UUID> visited, Set<UUID> inPath) {
        UUID taskId = task.getId();
        if (taskId == null) {
            throw new IllegalStateException("Task id is null");
        }

        if (inPath.contains(taskId)) {
            throw new InvalidWorkflowStructureException("Cyclic dependency detected at task " + taskId);
        }

        if (visited.contains(taskId)) {
            return;
        }

        inPath.add(taskId);

        List<UUID> deps = task.getDependencies();
        if (deps != null) {
            for (UUID depId : deps) {
                if (depId == null) {
                    throw new IllegalStateException("Dependency id is null for task " + taskId);
                }

                Task depTask = taskRepository.findById(depId);
                if (depTask == null) {

                    throw new InvalidWorkflowStructureException(
                            "Dependency task " + depId + " not found (referenced by task " + taskId + ")"
                    );
                }

                dfs(depTask, visited, inPath);
            }
        }


        inPath.remove(taskId);
        visited.add(taskId);
    }
}
