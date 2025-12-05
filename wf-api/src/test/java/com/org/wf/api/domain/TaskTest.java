package com.org.wf.api.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TaskTest {

    Workflow wf;

    @BeforeEach
    void setUp() {
        wf = new Workflow("test");
    }

    @Test
    void createTask() {
        Task task = new Task(wf.getId(), "Json scripts", List.of(), "payload");

        assertEquals(TaskStatus.PENDING, task.getStatus());
    }
}
