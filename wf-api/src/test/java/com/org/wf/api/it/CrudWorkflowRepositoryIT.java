package com.org.wf.api.it;

import com.org.wf.api.entity.WorkflowEntity;
import com.org.wf.api.repository.dao.CrudWorkflowRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class CrudWorkflowRepositoryIT extends AbstractPostgresIT {

    @Autowired
    CrudWorkflowRepository repo;

    @Test
    void saveAndLoad_workflow() {
        WorkflowEntity e = new WorkflowEntity();
        e.setName("it-test");
        e.setCreatedAt(Instant.now());
        e.setUpdatedAt(Instant.now());

        WorkflowEntity result = repo.save(e);

        var loaded = repo.findById(result.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getName()).isEqualTo("it-test");
    }
}
