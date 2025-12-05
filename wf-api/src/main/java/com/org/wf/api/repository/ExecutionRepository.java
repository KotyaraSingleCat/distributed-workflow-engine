package com.org.wf.api.repository;

import com.org.wf.api.domain.Execution;

public interface ExecutionRepository {
    void save(Execution execution);
    Execution findById(String id);
}
