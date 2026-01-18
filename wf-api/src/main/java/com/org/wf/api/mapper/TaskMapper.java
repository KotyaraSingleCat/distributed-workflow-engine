package com.org.wf.api.mapper;

import com.org.wf.api.domain.Task;
import com.org.wf.api.dto.TaskDto;
import com.org.wf.api.entity.TaskDependencyEntity;
import com.org.wf.api.entity.TaskDependencyId;
import com.org.wf.api.entity.TaskEntity;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(
        componentModel = "spring"
)
public interface TaskMapper {

    @Mapping(target = "workflowId", source = "workflow.id")
    @Mapping(target = "dependencies", source = "dependencies")
    Task toDomain(TaskEntity entity);

    @Mapping(target = "workflow", ignore = true)
    @Mapping(target = "dependencies", ignore = true)
    TaskEntity toEntity(Task task);

    TaskDto toDto(Task task);

    default UUID map(TaskDependencyEntity e) {
        return e.getId().getDependsOnTaskId();
    }

    @AfterMapping
    default void mapDeps(Task task, @MappingTarget TaskEntity entity) {
        entity.getDependencies().clear();

        if (task.getDependencies() == null || task.getDependencies().isEmpty()) {
            return;
        }

        for (UUID dependsOnId : task.getDependencies()) {
            TaskDependencyEntity dep = new TaskDependencyEntity();
            dep.setTask(entity);

            dep.getId().setDependsOnTaskId(dependsOnId);

            entity.getDependencies().add(dep);
        }
    }
}
