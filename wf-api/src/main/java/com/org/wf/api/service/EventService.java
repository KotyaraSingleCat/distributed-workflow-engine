package com.org.wf.api.service;

import com.org.wf.api.entity.ProcessedEventsEntity;
import com.org.wf.api.entity.TaskDependencyEntity;
import com.org.wf.api.kafka.events.EventEnvelope;
import com.org.wf.api.mapper.EventMapper;
import com.org.wf.api.repository.dao.CrudProcessedEventsRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class EventService {

    CrudProcessedEventsRepository repository;

    EventMapper mapper;

    @Transactional
    public synchronized boolean isEventProcessed(EventEnvelope event, UUID workflowId, UUID taskId) {
        Optional<ProcessedEventsEntity> result = repository.findById(event.eventId());
        if (result.isPresent()) {
            return true;
        }
        ProcessedEventsEntity entity = mapper.toEntity(event);
        entity.setWorkflowId(workflowId);
        entity.setTaskId(taskId);
        repository.save(entity);
        return false;
    }
}
