package com.example.task_tracker.service;

import com.example.task_tracker.dto.CommentRequest;
import com.example.task_tracker.dto.CommentResponse;
import com.example.task_tracker.dto.PageResponse;
import com.example.task_tracker.dto.TaskRequest;
import com.example.task_tracker.dto.TaskResponse;
import com.example.task_tracker.exception.InvalidStatusTransitionException;
import com.example.task_tracker.exception.TaskNotFoundException;
import com.example.task_tracker.model.Comment;
import com.example.task_tracker.model.Priority;
import com.example.task_tracker.model.Task;
import com.example.task_tracker.model.TaskStatus;
import com.example.task_tracker.model.User;
import com.example.task_tracker.repository.CommentRepository;
import com.example.task_tracker.repository.TaskRepository;
import com.example.task_tracker.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class TaskService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "status", "priority", "dueDate", "createdAt");

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository, CommentRepository commentRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
    }

    public PageResponse<TaskResponse> getAllTasks(String username, TaskStatus status, String q, boolean overdue, int page, int size, String sortParam) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, parseSort(sortParam));

        String trimmedQuery = (q != null) ? q.trim() : null;
        Page<TaskResponse> resultPage = taskRepository
                .searchTasks(username, status, trimmedQuery, overdue, LocalDate.now(), pageable)
                .map(TaskResponse::fromEntity);

        return PageResponse.fromPage(resultPage);
    }

    private Sort parseSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        String[] parts = sortParam.split(",");
        String field = parts[0].trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            field = "createdAt";
        }
        Sort.Direction direction = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim()))
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return Sort.by(direction, field);
    }

    public TaskResponse getTaskById(String username, Long id) {
        Task task = taskRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return TaskResponse.fromEntity(task);
    }

    public TaskResponse createTask(String username, TaskRequest request) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        Task task = new Task(
            request.getTitle(),
            request.getDescription(),
            request.getStatus() != null ? request.getStatus() : TaskStatus.TODO,
            request.getPriority() != null ? request.getPriority() : Priority.MEDIUM,
            request.getDueDate(),
            owner
        );
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    public TaskResponse updateTask(String username, Long id, TaskRequest request) {
        Task existing = taskRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new TaskNotFoundException(id));
        existing.setTitle(request.getTitle());
        existing.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            existing.setPriority(request.getPriority());
        }
        existing.setDueDate(request.getDueDate());
        return TaskResponse.fromEntity(taskRepository.save(existing));
    }

    public TaskResponse updateTaskStatus(String username, Long id, TaskStatus newStatus) {
        Task existing = taskRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new TaskNotFoundException(id));

        if (!isValidTransition(existing.getStatus(), newStatus)) {
            throw new InvalidStatusTransitionException(existing.getStatus(), newStatus);
        }

        existing.setStatus(newStatus);
        return TaskResponse.fromEntity(taskRepository.save(existing));
    }

    private boolean isValidTransition(TaskStatus current, TaskStatus target) {
        return (current == TaskStatus.TODO && target == TaskStatus.IN_PROGRESS)
            || (current == TaskStatus.IN_PROGRESS && target == TaskStatus.DONE);
    }

    public void deleteTask(String username, Long id) {
        Task existing = taskRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskRepository.delete(existing);
    }

    public List<CommentResponse> getCommentsForTask(String username, Long taskId) {
        Task task = taskRepository.findByIdAndUserUsername(taskId, username)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        return commentRepository.findByTaskIdOrderByCreatedAtAsc(task.getId()).stream()
                .map(CommentResponse::fromEntity)
                .toList();
    }

    public CommentResponse addCommentToTask(String username, Long taskId, CommentRequest request) {
        Task task = taskRepository.findByIdAndUserUsername(taskId, username)
                .orElseThrow(() -> new TaskNotFoundException(taskId));

        Comment comment = new Comment(request.getContent().trim(), username, task);
        return CommentResponse.fromEntity(commentRepository.save(comment));
    }
}
