package com.org.wf.api.mapper;

import com.org.wf.api.domain.Execution;
import com.org.wf.api.entity.ExecutionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring"
)
public interface ExecutionMapper {

    Execution toDomain(ExecutionEntity entity);

    @Mapping(target = "workflow", ignore = true)
    @Mapping(target = "task", ignore = true)
    ExecutionEntity toEntity(Execution execution);
}
