package com.example.task_tracker.service;

import com.example.task_tracker.dto.CommentRequest;
import com.example.task_tracker.dto.CommentResponse;
import com.example.task_tracker.dto.PageResponse;
import com.example.task_tracker.dto.TaskRequest;
import com.example.task_tracker.dto.TaskResponse;
import com.example.task_tracker.exception.InvalidStatusTransitionException;
import com.example.task_tracker.exception.TaskNotFoundException;
import com.example.task_tracker.model.Comment;
import com.example.task_tracker.model.Task;
import com.example.task_tracker.model.TaskStatus;
import com.example.task_tracker.model.User;
import com.example.task_tracker.repository.CommentRepository;
import com.example.task_tracker.repository.TaskRepository;
import com.example.task_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void getAllTasks_returnsPagedResponseForUser() {
        User alice = new User("alice", "hashed");
        Task t1 = new Task("Monthly Report", "Q4 summary", TaskStatus.DONE, alice);
        t1.setId(1L);
        Page<Task> page = new PageImpl<>(List.of(t1), PageRequest.of(0, 10), 1);

        when(taskRepository.searchTasks(eq("alice"), eq(TaskStatus.DONE), eq("report"), eq(false), any(LocalDate.class), any(Pageable.class)))
                .thenReturn(page);

        PageResponse<TaskResponse> result = taskService.getAllTasks("alice", TaskStatus.DONE, "report", false, 0, 10, "createdAt,desc");

        assertEquals(1, result.getContent().size());
        assertEquals("Monthly Report", result.getContent().get(0).getTitle());
    }

    @Test
    void getTaskById_whenBelongsToAnotherUser_throwsTaskNotFoundException() {
        when(taskRepository.findByIdAndUserUsername(1L, "bob")).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById("bob", 1L));
    }

    @Test
    void createTask_assignsOwnerAndDefaultsStatus() {
        User alice = new User("alice", "hashed");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

        TaskRequest request = new TaskRequest();
        request.setTitle("New Task");
        request.setDescription("Details");

        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        TaskResponse result = taskService.createTask("alice", request);

        assertEquals(10L, result.getId());
        assertEquals(TaskStatus.TODO, result.getStatus());
    }

    @Test
    void updateTaskStatus_doneToTodo_throwsInvalidStatusTransitionException() {
        User alice = new User("alice", "hashed");
        Task task = new Task("Done Task", "Desc", TaskStatus.DONE, alice);
        task.setId(1L);
        when(taskRepository.findByIdAndUserUsername(1L, "alice")).thenReturn(Optional.of(task));

        assertThrows(InvalidStatusTransitionException.class,
                () -> taskService.updateTaskStatus("alice", 1L, TaskStatus.TODO));
        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTask_whenNotOwnedByUser_throwsTaskNotFoundException() {
        when(taskRepository.findByIdAndUserUsername(1L, "bob")).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask("bob", 1L));
        verify(taskRepository, never()).delete(any());
    }

    @Test
    void addCommentToTask_whenOwned_savesAndReturnsComment() {
        User alice = new User("alice", "hashed");
        Task task = new Task("Task", "Desc", TaskStatus.TODO, alice);
        task.setId(1L);
        when(taskRepository.findByIdAndUserUsername(1L, "alice")).thenReturn(Optional.of(task));

        CommentRequest req = new CommentRequest();
        req.setContent("Looks good");

        when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> {
            Comment c = inv.getArgument(0);
            c.setId(5L);
            return c;
        });

        CommentResponse res = taskService.addCommentToTask("alice", 1L, req);

        assertEquals(5L, res.getId());
        assertEquals("Looks good", res.getContent());
        assertEquals("alice", res.getAuthorUsername());
    }
}
