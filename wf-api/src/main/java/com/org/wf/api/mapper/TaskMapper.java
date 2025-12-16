package com.org.wf.api.mapper;

import com.org.wf.api.domain.Task;
import com.org.wf.api.entity.TaskDependencyEntity;
import com.org.wf.api.entity.TaskDependencyId;
import com.org.wf.api.entity.TaskEntity;
import org.mapstruct.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Mapper(
        componentModel = "spring"
)
public interface TaskMapper {

    @Mapping(target = "dependencies", source = "dependencies", qualifiedByName = "depEntitiesToUuids")
    Task toDomain(TaskEntity entity);

    @Mapping(target = "dependencies", ignore = true)
    TaskEntity toEntity(Task task);

    @AfterMapping
    default void fillDependencies(Task domain, @MappingTarget TaskEntity entity) {
        entity.setDependencies(uuidsToDepEntities(domain.getId(), domain.getDependencies()));
    }

    @Named("depEntitiesToUuids")
    default List<UUID> depEntitiesToUuids(List<TaskDependencyEntity> deps) {
        if (deps == null) return List.of();
        return deps.stream()
                .map(TaskDependencyEntity::getId)
                .filter(Objects::nonNull)
                .map(TaskDependencyId::getDependsOnTaskId)
                .filter(Objects::nonNull)
                .toList();
    }

    default List<TaskDependencyEntity> uuidsToDepEntities(UUID taskId, List<UUID> dependsOnIds) {
        if (dependsOnIds == null || dependsOnIds.isEmpty()) return List.of();
        if (taskId == null) {
            throw new IllegalStateException("Task id must be set before mapping dependencies");
        }

        return dependsOnIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .map(dependsOn -> {
                    TaskDependencyId id = new TaskDependencyId();
                    id.setTaskId(taskId);
                    id.setDependsOnTaskId(dependsOn);

                    TaskDependencyEntity e = new TaskDependencyEntity();
                    e.setId(id);
                    return e;
                })
                .toList();
    }
}
