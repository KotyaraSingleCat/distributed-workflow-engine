package com.org.wf.api.exception;

import java.io.Serial;

public class WorkflowCannotRunException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public WorkflowCannotRunException(String message) {
        super(message);
    }
}
