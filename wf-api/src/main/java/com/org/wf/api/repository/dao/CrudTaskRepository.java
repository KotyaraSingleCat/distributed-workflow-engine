package com.org.wf.api.repository.dao;

import com.org.wf.api.entity.TaskEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface CrudTaskRepository extends CrudRepository<TaskEntity, UUID> {
}
