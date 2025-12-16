package com.org.wf.api.repository.inmemory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTaskRepositoryTest {

    InMemoryTaskRepository inMemoryTaskRepository;
    Workflow wf;
    Task task;

    @BeforeEach
    void setUp() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode payload = mapper.readTree("\"payload\"");
        inMemoryTaskRepository = new InMemoryTaskRepository();
        wf = new Workflow("test");
        wf.setId(UUID.randomUUID());
        task = new Task(wf.getId(), "Json scripts", List.of(), payload);
    }

    @Test
    void save() {
        Task taskResult = inMemoryTaskRepository.save(task);
        assertEquals(task, taskResult);
    }

    @Test
    void findByWorkflowId() {
        inMemoryTaskRepository.save(task);
        List<Task> tasks = inMemoryTaskRepository.findByWorkflowId(wf.getId());
        assertEquals(1, tasks.size());
    }

    @Test
    void findById() {
        Task result = inMemoryTaskRepository.save(task);
        Task taskResult = inMemoryTaskRepository.findById(result.getId());
        assertEquals(task, taskResult);
    }
}