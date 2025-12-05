package com.org.wf.api.repository.inmemory;

import com.org.wf.api.domain.Task;
import com.org.wf.api.domain.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTaskRepositoryTest {

    InMemoryTaskRepository inMemoryTaskRepository;
    Workflow wf;
    Task task;

    @BeforeEach
    void setUp() {
        inMemoryTaskRepository = new InMemoryTaskRepository();
        wf = new Workflow("test");
        task = new Task(wf.getId(), "Json scripts", List.of(), "pay");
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
        inMemoryTaskRepository.save(task);
        Task taskResult = inMemoryTaskRepository.findById(task.getId());
        assertEquals(task, taskResult);
    }
}