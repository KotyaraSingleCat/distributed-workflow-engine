package com.org.wf.api.repository.inmemory;

import com.org.wf.api.domain.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryWorkflowRepositoryTest {

    InMemoryWorkflowRepository inMemoryWorkflowRepository;
    Workflow wf;

    @BeforeEach
    void setUp() {
        inMemoryWorkflowRepository = new InMemoryWorkflowRepository();
        wf = new Workflow("test");
    }

    @Test
    void save() {
        Workflow workflow = inMemoryWorkflowRepository.save(wf);
        assertEquals(wf, workflow);
    }

    @Test
    void findById() {
        inMemoryWorkflowRepository.save(wf);
        Workflow workflow = inMemoryWorkflowRepository.findById(wf.getId());
        assertEquals(wf, workflow);
    }

    @Test
    void findAll() {
        Workflow wf2 = new Workflow("test2");
        inMemoryWorkflowRepository.save(wf);
        inMemoryWorkflowRepository.save(wf2);
        assertEquals(2, inMemoryWorkflowRepository.findAll().size());
    }
}