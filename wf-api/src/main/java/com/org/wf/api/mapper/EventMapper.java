package com.org.wf.api.mapper;

import com.org.wf.api.entity.ProcessedEventsEntity;
import com.org.wf.api.kafka.events.EventEnvelope;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring"
)
public interface EventMapper {

    @Mapping(source = "occurredAt", target = "processedAt")
    ProcessedEventsEntity toEntity(EventEnvelope event);
}
