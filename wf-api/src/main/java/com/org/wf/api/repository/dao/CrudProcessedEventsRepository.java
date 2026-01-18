package com.org.wf.api.repository.dao;

import com.org.wf.api.entity.ProcessedEventsEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface CrudProcessedEventsRepository extends CrudRepository <ProcessedEventsEntity, UUID> {
}
