package com.org.wf.api.controller

import com.org.wf.api.domain.WorkflowStatus
import com.org.wf.api.dto.AddNewTaskRequest
import com.org.wf.api.dto.CreateResponse
import com.org.wf.api.dto.CreateWorkflowRequest
import com.org.wf.api.dto.DoneTaskRequest
import com.org.wf.api.dto.GetWorkflowResponse
import com.org.wf.api.service.WorkflowService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/workflows")
class WorkflowController (
    private val service: WorkflowService
) {

    @PostMapping
    fun create(@RequestBody @Valid create: CreateWorkflowRequest) : CreateResponse { return service.create(create) }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: String) : GetWorkflowResponse { return service.getById(id) }

    @PostMapping("/{id}/tasks")
    fun addNewTask(
        @PathVariable id: String,
        @RequestBody newTask: AddNewTaskRequest
    ) : GetWorkflowResponse {
        return service.addNewTask(id, newTask)
    }

    @PostMapping("/{id}/start")
    fun startWorkflow(@PathVariable id: String) : GetWorkflowResponse {
        return service.startWorkflow(id)
    }

    @PostMapping("/{id}/tasks/{taskId}/run")
    fun runTask(
        @PathVariable id: String,
        @PathVariable taskId: String
    ) : GetWorkflowResponse {
        return service.runTask(id, taskId)
    }

    @PostMapping("/{id}/tasks/{taskId}/done")
    fun doneTask(
        @PathVariable id: String,
        @PathVariable taskId: String,
        @RequestBody request: DoneTaskRequest
    ) : GetWorkflowResponse {
        return service.doneTask(id, taskId, request)
    }

    @GetMapping
    fun filterTask(
        @RequestParam(required = false) status: WorkflowStatus?,
        @RequestParam(required = false) createdFrom: String?,
        @RequestParam(required = false) createdTo: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
        ) : List<GetWorkflowResponse> {
        return service.filterTask(status, createdFrom, createdTo, page, size)
    }
}