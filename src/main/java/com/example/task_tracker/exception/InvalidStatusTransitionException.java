package com.example.task_tracker.exception;

import com.example.task_tracker.model.TaskStatus;

public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(TaskStatus current, TaskStatus target) {
        super("Cannot change task status from " + current + " to " + target);
    }
}
