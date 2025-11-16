package com.org.wf.api.controller

import com.org.wf.api.dao.WorkflowStatus
import com.org.wf.api.dto.AddNewTaskRequest
import com.org.wf.api.dto.CreateResponse
import com.org.wf.api.dto.GetWorkflowResponse
import com.org.wf.api.service.WorkflowService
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
    fun create(name: String) : CreateResponse { return service.create(name) }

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
        return service.runTask()
    }

    @PostMapping("/{id}/tasks/{taskId}/done")
    fun doneTask(
        @PathVariable id: String,
        @PathVariable taskId: String
    ) : GetWorkflowResponse {
        return service.doneTask()
    }

    @GetMapping
    fun filterTask(
        @RequestParam status: String,
        @RequestParam createdFrom: String,
        @RequestParam createdTo: String,
        @RequestParam page: String,
        @RequestParam size: String
        ) : GetWorkflowResponse {
        return service.filterTask()
    }
}