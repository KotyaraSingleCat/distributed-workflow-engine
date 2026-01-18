package com.org.wf.worker.client;

import com.org.wf.worker.domain.TaskDto;
import com.org.wf.worker.domain.WorkflowDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WfApiClient {

    RestClient restClient;

    public WorkflowDto getWorkflow(UUID workflowId) {
        return restClient.get()
                .uri("/{workflowId}", workflowId)
                .retrieve()
                .body(WorkflowDto.class);
    }

    public TaskDto getTask(UUID workflowId, UUID taskId) {
        return restClient.get()
                .uri("/{workflowId}/tasks/{taskId}", workflowId, taskId)
                .retrieve()
                .body(TaskDto.class);
    }
}
