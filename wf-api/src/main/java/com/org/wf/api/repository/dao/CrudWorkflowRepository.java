package com.org.wf.api.repository.dao;

import com.org.wf.api.entity.WorkflowEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface CrudWorkflowRepository extends CrudRepository<WorkflowEntity, UUID> {

    @Modifying
    @Query("""
                    UPDATE WorkflowEntity workflow
                    SET workflow.status = :status
                    WHERE workflow.id = :workflow
            """)
    void updateTaskStatus(@Param("workflow") UUID workflow, @Param("status") String status);

    @Query("""
            SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
            FROM TaskEntity t
            WHERE t.workflow.id = :workflowId
              AND t.status <> 'COMPLETED'
            """)
    boolean existsNotCompletedTasks(@Param("workflowId") UUID workflowId);
}
