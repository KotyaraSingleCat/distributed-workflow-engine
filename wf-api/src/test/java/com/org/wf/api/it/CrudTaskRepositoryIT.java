package com.org.wf.api.it;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.api.entity.TaskEntity;
import com.org.wf.api.entity.WorkflowEntity;
import com.org.wf.api.repository.dao.CrudTaskRepository;
import com.org.wf.api.repository.dao.CrudWorkflowRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CrudTaskRepositoryIT extends AbstractPostgresIT{

    @Autowired
    CrudTaskRepository taskRepository;

    @Autowired
    CrudWorkflowRepository workflowRepository;

    @Test
    void saveAndFindByWorkflowId() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode payload = mapper.readTree("\"payload\"");

        WorkflowEntity e = new WorkflowEntity();
        e.setName("it-test");
        e.setCreatedAt(Instant.now());
        e.setStatus("DRAFT");
        e.setUpdatedAt(Instant.now());

        TaskEntity t = new TaskEntity();
        t.setWorkflow(e);
        t.setStatus("PENDING");
        t.setType("HTTP");
        t.setPayload(payload);

        workflowRepository.save(e);
        taskRepository.save(t);

        List<TaskEntity> tasksResult = taskRepository.findByWorkflowId(t.getWorkflow().getId());

        assertEquals(1, tasksResult.size());
    }
}
