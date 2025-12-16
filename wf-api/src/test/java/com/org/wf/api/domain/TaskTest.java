package com.org.wf.api.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    void createTask() throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode payload = mapper.readTree("\"payload\"");
        Task task = new Task(wf.getId(), "Json scripts", List.of(), payload);

        assertEquals(TaskStatus.PENDING, task.getStatus());
    }
}
