package com.org.wf.api.mapper;

import com.org.wf.api.domain.Execution;
import com.org.wf.api.entity.ExecutionEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring"
)
public interface ExecutionMapper {

    Execution toDomain(ExecutionEntity entity);

    ExecutionEntity toEntity(Execution execution);
}
