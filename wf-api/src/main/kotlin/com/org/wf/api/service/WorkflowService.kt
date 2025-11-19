package com.org.wf.api.service

import com.org.wf.api.dao.Task
import com.org.wf.api.domain.TaskStatus
import com.org.wf.api.dao.Workflow
import com.org.wf.api.domain.WorkflowStatus
import com.org.wf.api.dto.AddNewTaskRequest
import com.org.wf.api.dto.CreateResponse
import com.org.wf.api.dto.CreateWorkflowRequest
import com.org.wf.api.dto.DoneTaskRequest
import com.org.wf.api.dto.GetWorkflowResponse
import com.org.wf.api.dto.TaskDto
import com.org.wf.api.exception.EntityNotFoundException
import com.org.wf.api.exception.WorkflowNotRunException
import com.org.wf.api.repository.ExecutionRepository
import com.org.wf.api.repository.TaskRepository
import com.org.wf.api.repository.WorkflowRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.UUID
import kotlin.jvm.optionals.getOrElse
import kotlin.math.min

@Service
class WorkflowService(
    private val workflowRepository: WorkflowRepository,
    private val taskRepository: TaskRepository,
    private val executionRepository: ExecutionRepository
) {

    fun create(create: CreateWorkflowRequest) : CreateResponse {
        val workflow = workflowRepository.save(Workflow( name = create.name, status = WorkflowStatus.DRAFT))
        return CreateResponse(workflow.id, workflow.name, workflow.status, workflow.createdAt)
    }

    fun getById(id: String) : GetWorkflowResponse {
        val uuid = UUID.fromString(id)
        val workflow = workflowRepository.findById(uuid)
        if(workflow.isPresent) {
            return createWorkflowDto(workflow.get())
        }
        throw EntityNotFoundException(UUID.fromString(id), "Workflow")
    }

    fun addNewTask(id: String, newTask: AddNewTaskRequest) : GetWorkflowResponse {
        val workflowId = UUID.fromString(id)
        val workflow = workflowRepository.findById(workflowId)
            .orElseThrow { EntityNotFoundException(workflowId, "Workflow") }

        if (workflow.status != WorkflowStatus.DRAFT) {
            throw IllegalStateException("Workflow with id $id is not in DRAFT status")
        }

        val dependsOnIds: List<UUID> = newTask.dependsOn.map { raw ->
            try {
                UUID.fromString(raw)
            } catch (e: IllegalArgumentException) {
                throw IllegalArgumentException("Invalid dependsOn id: $raw")
            }
        }

        val existingTasks = taskRepository.findByWorkflowId(workflowId)
        val existingIds = existingTasks.mapNotNull { it.id }.toSet()

        if (!existingIds.containsAll(dependsOnIds)) {
            throw IllegalArgumentException("Some dependsOn tasks do not exist in workflow $workflowId")
        }

        val task = Task(
            id = null,
            workflowId = workflowId,
            name = newTask.name,
            type = newTask.type,
            payload = newTask.payload,
            dependsOn = dependsOnIds,
            timeoutSec = newTask.timeoutSec,
            maxAttempts = newTask.maxAttempts,
            attempt = 0,
            status = TaskStatus.PENDING
        )

        taskRepository.save(task)

        return createWorkflowDto(workflow)
    }

    fun startWorkflow(id: String): GetWorkflowResponse {
        val workflowId = UUID.fromString(id)
        val workflow = workflowRepository.findById(workflowId)
            .orElseThrow { EntityNotFoundException(workflowId, "Workflow") }

        val tasks = taskRepository.findByWorkflowId(workflowId)

        if (workflow.status != WorkflowStatus.DRAFT) {
            throw IllegalStateException("Workflow with id $id is not in DRAFT status")
        }
        if (tasks.isEmpty()) {
            throw IllegalStateException("Workflow with id $id has no tasks and cannot be started")
        }

        workflow.status = WorkflowStatus.RUNNING
        val saved = workflowRepository.save(workflow)

        return createWorkflowDto(saved)
    }

    fun runTask(id: String, taskId: String) : GetWorkflowResponse {
        val workflowOpt = workflowRepository.findById(UUID.fromString(id))
        if (!workflowOpt.isPresent) {
            throw EntityNotFoundException(UUID.fromString(id), "Workflow")
        }
        val workflow = workflowOpt.get()
        if(workflow.status != WorkflowStatus.RUNNING) {
            throw WorkflowNotRunException(workflow.id)
        }
        val task = taskRepository.findById(UUID.fromString(taskId)).getOrElse { throw EntityNotFoundException(UUID.fromString(taskId), "Task") }
        if (task.workflowId != workflow.id) {
            throw IllegalStateException("Task $taskId does not belong to workflow $id")
        }
        val dependencyTasks = task.dependsOn.map { depId ->
            taskRepository.findById(depId).orElseThrow {
                IllegalArgumentException("Dependency task $depId not found in workflow $id")
            }
        }
        if (task.status != TaskStatus.PENDING || dependencyTasks.any { it.status != TaskStatus.SUCCEEDED}) {
            throw IllegalStateException("Task with id $taskId is not in pending state or has unmet dependencies")
        }
        task.status = TaskStatus.RUNNING
        taskRepository.save(task)
        return createWorkflowDto(workflow)
    }

    fun doneTask(id: String, taskId: String, request: DoneTaskRequest): GetWorkflowResponse {
        val workflowId = UUID.fromString(id)
        val taskUuid = UUID.fromString(taskId)

        val workflow = workflowRepository.findById(workflowId)
            .orElseThrow { EntityNotFoundException(workflowId, "Workflow") }

        val task = taskRepository.findById(taskUuid)
            .orElseThrow { EntityNotFoundException(taskUuid, "Task") }

        if (task.workflowId != workflowId) {
            throw IllegalStateException("Task $taskId does not belong to workflow $id")
        }

        if (workflow.status != WorkflowStatus.RUNNING) {
            throw IllegalStateException("Workflow $id must be RUNNING to complete tasks")
        }

        if (task.status != TaskStatus.RUNNING) {
            throw IllegalStateException("Task $taskId must be RUNNING to be completed")
        }

        task.status = if (request.success) TaskStatus.SUCCEEDED else TaskStatus.FAILED
        taskRepository.save(task)

        val allTasks = taskRepository.findByWorkflowId(workflowId)

        workflow.status = when {
            !request.success -> WorkflowStatus.FAILED                  // fail fast
            allTasks.all { it.status == TaskStatus.SUCCEEDED } ->
                WorkflowStatus.SUCCEEDED
            else -> WorkflowStatus.RUNNING
        }

        workflowRepository.save(workflow)

        return createWorkflowDto(workflow)
    }


    fun filterTask(status: WorkflowStatus?, createdFrom: String?, createdTo: String?, page: Int, size: Int) : List<GetWorkflowResponse> {
        val fromDt: LocalDateTime? = createdFrom?.let { LocalDateTime.parse(it) }
        val toDt: LocalDateTime? = createdTo?.let { LocalDateTime.parse(it) }

        val all = workflowRepository.findAll()

        val filtered = all
            .asSequence()
            .filter { wf -> status == null || wf.status == status }
            .filter { wf -> fromDt == null || !wf.createdAt.isBefore(fromDt) }
            .filter { wf -> toDt == null || !wf.createdAt.isAfter(toDt) }
            .sortedByDescending { it.createdAt }
            .toList()

        val fromIndex = page * size
        val toIndex = min(fromIndex + size, filtered.size)

        val pageItems = if (fromIndex >= filtered.size) {
            emptyList()
        } else {
            filtered.subList(fromIndex, toIndex)
        }

        return pageItems.map { wf -> createWorkflowDto(wf) }
    }

    private fun createWorkflowDto(workflow: Workflow) : GetWorkflowResponse {
        val tasks = taskRepository.findByWorkflowId(workflow.id)
        val taskList = tasks.stream().map { task -> TaskDto(task.id, task.name, task.type, task.payload, task.dependsOn, task.timeoutSec, task.maxAttempts, task.attempt, task.status, task.createdAt) }.toList()
        return GetWorkflowResponse(workflow.id, workflow.name, workflow.status, workflow.createdAt, taskList)
    }
}