package com.org.wf.api.handler

import com.org.wf.api.dto.ErrorDto
import com.org.wf.api.exception.EntityNotFoundException
import com.org.wf.api.exception.WorkflowNotRunException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class WorkflowHandler {

    @ExceptionHandler(EntityNotFoundException::class)
    fun handleEntityNotFoundException(ex: EntityNotFoundException): ResponseEntity<ErrorDto> {

        val errorMessage = ErrorDto(ex.message!!)
        return ResponseEntity(errorMessage, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleException(ex: IllegalArgumentException): ResponseEntity<ErrorDto> {
        val errorMessage = ErrorDto(ex.message!!)
        return ResponseEntity(errorMessage, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalState(ex: IllegalStateException): ResponseEntity<ErrorDto> =
        ResponseEntity(ErrorDto(ex.message ?: "Invalid state"), HttpStatus.BAD_REQUEST)

    @ExceptionHandler(WorkflowNotRunException::class)
    fun handleWorkflowNotRun(ex: WorkflowNotRunException): ResponseEntity<ErrorDto> =
        ResponseEntity(ErrorDto(ex.message ?: "Workflow is not running"), HttpStatus.BAD_REQUEST)

}