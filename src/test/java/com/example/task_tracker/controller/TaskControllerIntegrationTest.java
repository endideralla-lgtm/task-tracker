package com.example.task_tracker.controller;

import com.example.task_tracker.model.Priority;
import com.example.task_tracker.model.Task;
import com.example.task_tracker.model.TaskStatus;
import com.example.task_tracker.model.User;
import com.example.task_tracker.repository.CommentRepository;
import com.example.task_tracker.repository.TaskRepository;
import com.example.task_tracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User alice;
    private User bob;
    private Long aliceTaskId;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        taskRepository.deleteAll();
        userRepository.deleteAll();

        alice = userRepository.save(new User("alice", passwordEncoder.encode("secret123")));
        bob = userRepository.save(new User("bob", passwordEncoder.encode("secret456")));

        Task aTask = taskRepository.save(new Task("Alice Task", "Private to Alice", TaskStatus.TODO, alice));
        taskRepository.save(new Task("Bob Task", "Private to Bob", TaskStatus.TODO, bob));

        aliceTaskId = aTask.getId();
    }

    @Test
    void passwordIsStoredAsBCryptHash_notPlainText() {
        assertNotEquals("secret123", alice.getPassword());
        assertTrue(passwordEncoder.matches("secret123", alice.getPassword()));
    }

    @Test
    void unauthenticatedRequest_returns401() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error", is("Unauthorized")));
    }

    @Test
    void userSeesOnlyTheirOwnTasks() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .with(httpBasic("alice", "secret123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("Alice Task")))
                .andExpect(jsonPath("$.totalElements", is(1)));
    }

    @Test
    void accessingAnotherUsersTask_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/{id}", aliceTaskId)
                        .with(httpBasic("bob", "secret456")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", is("Not Found")));

        mockMvc.perform(patch("/api/tasks/{id}/status", aliceTaskId)
                        .with(httpBasic("bob", "secret456"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"IN_PROGRESS\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/tasks/{id}", aliceTaskId)
                        .with(httpBasic("bob", "secret456")))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAndFilterOverdueTasks_forAuthenticatedUser() throws Exception {
        taskRepository.save(new Task("Alice Overdue", "Late", TaskStatus.TODO, Priority.HIGH, LocalDate.now().minusDays(1), alice));
        taskRepository.save(new Task("Bob Overdue", "Bob's late task", TaskStatus.TODO, Priority.HIGH, LocalDate.now().minusDays(1), bob));

        mockMvc.perform(get("/api/tasks")
                        .with(httpBasic("alice", "secret123"))
                        .param("overdue", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", is("Alice Overdue")))
                .andExpect(jsonPath("$.content[0].overdue", is(true)));
    }

    @Test
    void addAndListComments_forOwnedTask_succeeds() throws Exception {
        mockMvc.perform(post("/api/tasks/{id}/comments", aliceTaskId)
                        .with(httpBasic("alice", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"First progress note\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content", is("First progress note")))
                .andExpect(jsonPath("$.authorUsername", is("alice")));

        mockMvc.perform(get("/api/tasks/{id}/comments", aliceTaskId)
                        .with(httpBasic("alice", "secret123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].content", is("First progress note")));
    }

    @Test
    void deletingTask_cascadesAndDeletesItsComments() throws Exception {
        mockMvc.perform(post("/api/tasks/{id}/comments", aliceTaskId)
                        .with(httpBasic("alice", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Will be deleted with task\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/tasks/{id}", aliceTaskId)
                        .with(httpBasic("alice", "secret123")))
                .andExpect(status().isNoContent());

        assertTrue(commentRepository.findByTaskIdOrderByCreatedAtAsc(aliceTaskId).isEmpty());
    }
}
