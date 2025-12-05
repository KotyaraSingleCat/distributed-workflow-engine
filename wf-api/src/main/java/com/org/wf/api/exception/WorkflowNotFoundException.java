package com.org.wf.api.exception;

import java.io.Serial;

public class WorkflowNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public WorkflowNotFoundException(String message) {
        super(message);
    }
}
