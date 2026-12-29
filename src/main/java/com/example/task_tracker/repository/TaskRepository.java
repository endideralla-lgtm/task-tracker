package com.example.task_tracker.repository;

import com.example.task_tracker.model.Task;
import com.example.task_tracker.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
        SELECT t FROM Task t
        WHERE t.user.username = :username
          AND (:status IS NULL OR t.status = :status)
          AND (:q IS NULL OR :q = ''
               OR LOWER(t.title) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:overdue = false OR (t.dueDate IS NOT NULL AND t.dueDate < :today AND t.status <> com.example.task_tracker.model.TaskStatus.DONE))
        """)
    Page<Task> searchTasks(
            @Param("username") String username,
            @Param("status") TaskStatus status,
            @Param("q") String q,
            @Param("overdue") boolean overdue,
            @Param("today") LocalDate today,
            Pageable pageable
    );

    Optional<Task> findByIdAndUserUsername(Long id, String username);
}
