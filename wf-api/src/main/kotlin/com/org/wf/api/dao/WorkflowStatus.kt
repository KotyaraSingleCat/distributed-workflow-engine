package com.org.wf.api.dao

enum class WorkflowStatus {
    DRAFT,
    RUNNING,
    SUCCEEDED,
    FAILED;

    fun canTransitionTo(next: WorkflowStatus): Boolean = when (this) {
        DRAFT -> next == RUNNING
        RUNNING -> next == SUCCEEDED || next == FAILED
        SUCCEEDED, FAILED -> false
    }
}