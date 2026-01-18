package com.org.wf.api.repository.dao;

import com.org.wf.api.entity.TaskEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CrudTaskRepository extends CrudRepository<TaskEntity, UUID> {

    List<TaskEntity> findByWorkflowId(UUID workflowId);

    @Modifying
    @Query("UPDATE TaskEntity task SET task.status = :status WHERE task.id = :taskId")
    void updateTaskStatus(@Param("taskId") UUID taskId, @Param("status") String status);
}
