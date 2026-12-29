package com.example.task_tracker.controller;

import com.example.task_tracker.dto.*;
import com.example.task_tracker.model.TaskStatus;
import com.example.task_tracker.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> currentUser(Principal principal) {
        return ResponseEntity.ok(Map.of("username", principal.getName()));
    }

    @GetMapping
    public ResponseEntity<PageResponse<TaskResponse>> getAllTasks(
            Principal principal,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "false") boolean overdue,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        return ResponseEntity.ok(taskService.getAllTasks(principal.getName(), status, q, overdue, page, size, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(Principal principal, @PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(principal.getName(), id));
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            Principal principal,
            @Validated(OnCreate.class) @RequestBody TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(principal.getName(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(principal.getName(), id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(taskService.updateTaskStatus(principal.getName(), id, request.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(Principal principal, @PathVariable Long id) {
        taskService.deleteTask(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(Principal principal, @PathVariable Long id) {
        return ResponseEntity.ok(taskService.getCommentsForTask(principal.getName(), id));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.addCommentToTask(principal.getName(), id, request));
    }
}
