package com.org.wf.api.it;

import com.org.wf.api.entity.TaskEntity;
import com.org.wf.api.entity.WorkflowEntity;
import com.org.wf.api.repository.dao.CrudTaskRepository;
import com.org.wf.api.repository.dao.CrudWorkflowRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class CrudTaskRepositoryIT extends AbstractPostgresIT{

    @Autowired
    CrudTaskRepository taskRepository;

    @Autowired
    CrudWorkflowRepository workflowRepository;

    @Test
    void saveAndFindByWorkflowId() {
        WorkflowEntity e = new WorkflowEntity();
        e.setName("it-test");
        e.setCreatedAt(Instant.now());
        e.setUpdatedAt(Instant.now());
    }
}
