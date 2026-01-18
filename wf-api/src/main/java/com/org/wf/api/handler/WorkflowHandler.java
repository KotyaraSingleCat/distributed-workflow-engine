package com.org.wf.api.handler;

import com.org.wf.api.dto.ErrorDto;
import com.org.wf.api.exception.InvalidWorkflowStructureException;
import com.org.wf.api.exception.TaskNotFoundException;
import com.org.wf.api.exception.WorkflowCannotRunException;
import com.org.wf.api.exception.WorkflowNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class WorkflowHandler {

    @ExceptionHandler(WorkflowNotFoundException.class)
    public ResponseEntity<ErrorDto> handleWorkflowNotFoundException(WorkflowNotFoundException ex) {
        return ResponseEntity.status(404).body(new ErrorDto("WORKFLOW_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(WorkflowCannotRunException.class)
    public ResponseEntity<ErrorDto> handleWorkflowCannotRunException(WorkflowCannotRunException ex) {
        return ResponseEntity.status(409).body(new ErrorDto("WORKFLOW_CANNOT_RUN", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        return ResponseEntity.status(400).body(new ErrorDto("VALIDATION_ERROR", ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(InvalidWorkflowStructureException.class)
    public ResponseEntity<ErrorDto> handleInvalidWorkflowStructureException(InvalidWorkflowStructureException ex) {
        return ResponseEntity.status(409).body(new ErrorDto("VALIDATION_ERROR", ex.getMessage()));
    }

    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorDto> handleTaskNotFoundException(TaskNotFoundException ex) {
        return ResponseEntity.status(404).body(new ErrorDto("TASK_NOT_FOUND", ex.getMessage()));
    }
}
