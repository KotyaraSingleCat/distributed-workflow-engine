package com.org.wf.api.mapper;

import com.org.wf.api.domain.Workflow;
import com.org.wf.api.dto.WorkflowDto;
import com.org.wf.api.entity.WorkflowEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
        componentModel = "spring",
        uses = { TaskMapper.class }
)
public interface WorkflowMapper {

    WorkflowDto toDto(Workflow workflow);

    Workflow toDomain(WorkflowDto dto);

    Workflow toDomain(WorkflowEntity entity);

    @Mapping(target = "tasks", ignore = true)
    WorkflowEntity toEntity(Workflow workflow);

    @Mapping(target = "tasks", ignore = true)
    void updateEntity(Workflow src, @MappingTarget WorkflowEntity dst);
}
