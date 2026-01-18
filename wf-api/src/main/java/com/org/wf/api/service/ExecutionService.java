package com.org.wf.api.service;

import com.org.wf.api.domain.Execution;
import com.org.wf.api.kafka.events.TaskFinished;
import com.org.wf.api.kafka.events.task.TaskStarted;
import com.org.wf.api.repository.ExecutionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class ExecutionService {

    ExecutionRepository executionRepository;

    @Transactional
    public void startTask(TaskStarted task) {
        Execution existing = executionRepository.findByWorkflowIdAndTaskIdAndWorkerId(
                task.workflowId(), task.taskId(), task.workerId()
        );

        if (existing != null) {
            return;
        }

        Execution e = new Execution();
        e.setWorkflowId(task.workflowId());
        e.setTaskId(task.taskId());
        e.setStartedAt(task.startedAt());
        e.setStatus("RUNNING");
        e.setDetails(null);

        executionRepository.save(e);
    }

    @Transactional
    public void finishTask(TaskFinished task) {
        Execution e = executionRepository.findByWorkflowIdAndTaskIdAndWorkerId(
                task.workflowId(), task.taskId(), task.workerId()
        );

        if (e == null) {
            e = new Execution();
            e.setWorkflowId(task.workflowId());
            e.setTaskId(task.taskId());
            e.setStartedAt(null);
        }

        e.setFinishedAt(task.finishedAt());
        e.setStatus(task.status().name());
        e.setDetails("");

        executionRepository.save(e);
    }
}
