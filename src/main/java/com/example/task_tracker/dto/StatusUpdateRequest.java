package com.example.task_tracker.dto;

import com.example.task_tracker.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    private TaskStatus status;

    public StatusUpdateRequest() {
    }

    public StatusUpdateRequest(TaskStatus status) {
        this.status = status;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
