package com.org.wf.api.mapper;

import com.org.wf.api.domain.Workflow;
import com.org.wf.api.dto.WorkflowDto;
import com.org.wf.api.entity.WorkflowEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring"
)
public interface WorkflowMapper {

    WorkflowDto toDto(Workflow workflow);

    Workflow toDomain(WorkflowDto dto);

    Workflow toDomain(WorkflowEntity entity);

    WorkflowEntity toEntity(Workflow workflow);
}
