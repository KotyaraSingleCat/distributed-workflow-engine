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

@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class ExecutionService {

    ExecutionRepository executionRepository;

    @Transactional
    public void startTask(TaskStarted task) {
        executionRepository.save(new Execution());
    }

    @Transactional
    public void finishTask(TaskFinished task) {
        executionRepository.save(new Execution());
    }
}
