package com.org.wf.api.service

import com.org.wf.api.dao.Task
import com.org.wf.api.dao.Workflow
import com.org.wf.api.dao.WorkflowStatus
import com.org.wf.api.dto.AddNewTaskRequest
import com.org.wf.api.dto.CreateResponse
import com.org.wf.api.dto.GetWorkflowResponse
import com.org.wf.api.dto.TaskDto
import com.org.wf.api.repository.ExecutionRepository
import com.org.wf.api.repository.TaskRepository
import com.org.wf.api.repository.WorkflowRepository
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.streams.toList

@Service
class WorkflowService(
    private val workflowRepository: WorkflowRepository,
    private val taskRepository: TaskRepository,
    private val executionRepository: ExecutionRepository
) {

    fun create(name: String) : CreateResponse {
        val workflow = workflowRepository.save(Workflow(null, name, WorkflowStatus.DRAFT))
        return CreateResponse(workflow.name, workflow.status, workflow.createdAt)
    }

    fun getById(id: String) : GetWorkflowResponse {
        val uuid = UUID.fromString(id)
        val workflow = workflowRepository.findById(uuid)
        if(workflow.isPresent) {
            return createWorkflowDto(workflow.get())
        }
        throw IllegalArgumentException("Workflow with id $id not found")
    }

    fun addNewTask(id: String, newTask: AddNewTaskRequest) : GetWorkflowResponse {
        val dependsOn: List<UUID> = newTask.dependsOn.mapNotNull {
            try {
                UUID.fromString(it)
            } catch (e: IllegalArgumentException) {
                null
            }
        }
        val task = Task(
            null,
            UUID.fromString(id),
            newTask.name,
            newTask.type,
            newTask.payload,
            dependsOn,
            newTask.timeoutSec,
            newTask.maxAttempts,
            0,
            "CREATED")
        val result = taskRepository.save(task)
        val workflow = workflowRepository.findById(result.workflowId)
        return createWorkflowDto(workflow.get())
    }

    fun startWorkflow(id: String) : GetWorkflowResponse {
        val workflow = workflowRepository.findById(UUID.fromString(id))
        if (workflow.isPresent) {
            val tasks = taskRepository.findByWorkflowId(workflow.get().id)
            if(workflow.get().status == WorkflowStatus.DRAFT && tasks.isNotEmpty()) {
                workflow.get().status = WorkflowStatus.RUNNING
                val result = workflowRepository.save(workflow.get())
                return createWorkflowDto(result)
            }
        }
        throw IllegalArgumentException("Workflow with id $id not found")
    }

    fun runTask(id: String, taskId: String) : GetWorkflowResponse {
        val workflowOpt = workflowRepository.findById(UUID.fromString(id))
        if (workflowOpt.isPresent) {
            val workflow = workflowOpt.get()
            if(workflow.status != WorkflowStatus.RUNNING) {

            }
        }
        throw IllegalArgumentException("Workflow with id $id not found")
    }

    fun doneTask() : GetWorkflowResponse {
    }

    fun filterTask() : GetWorkflowResponse {
    }

    private fun createWorkflowDto(workflow: Workflow) : GetWorkflowResponse {
        val tasks = taskRepository.findByWorkflowId(workflow.id)
        val taskList = tasks.stream().map { task -> TaskDto(task.id, task.name, task.type, task.payload, task.dependsOn, task.timeoutSec, task.maxAttempts, task.attempt, task.status, task.createdAt) }.toList()
        return GetWorkflowResponse(workflow.id, workflow.name, workflow.status, workflow.createdAt, taskList)
    }
}