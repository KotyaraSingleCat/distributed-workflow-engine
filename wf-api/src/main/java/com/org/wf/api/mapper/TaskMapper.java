package com.org.wf.api.mapper;

import com.org.wf.api.domain.Task;
import com.org.wf.api.entity.TaskEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring"
)
public interface TaskMapper {

    Task toDomain(TaskEntity entity);

    TaskEntity toEntity(Task task);
}
