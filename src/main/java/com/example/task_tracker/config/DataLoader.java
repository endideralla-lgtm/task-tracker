package com.example.task_tracker.config;

import com.example.task_tracker.model.Priority;
import com.example.task_tracker.model.Task;
import com.example.task_tracker.model.TaskStatus;
import com.example.task_tracker.model.User;
import com.example.task_tracker.repository.TaskRepository;
import com.example.task_tracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Configuration
@Profile("!prod")
public class DataLoader {

    @Value("${app.demo.password:password123}")
    private String demoPassword;

    @Bean
    CommandLineRunner loadSampleData(
            UserRepository userRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                User Endi = userRepository.save(new User("Endi", passwordEncoder.encode("myCustomPassword456")));
                User alice = userRepository.save(new User("alice", passwordEncoder.encode(demoPassword)));
                User bob = userRepository.save(new User("bob", passwordEncoder.encode(demoPassword)));

                taskRepository.saveAll(List.of(
                    new Task("Alice's Monthly Report", "Prepare Q4 metrics", TaskStatus.IN_PROGRESS, Priority.HIGH, LocalDate.now().plusDays(2), alice),
                    new Task("Alice's Overdue Review", "Review pull requests", TaskStatus.TODO, Priority.MEDIUM, LocalDate.now().minusDays(2), alice),
                    new Task("Bob's Secret Project", "Confidential roadmap", TaskStatus.TODO, Priority.HIGH, LocalDate.now().plusDays(5), bob),
                    new Task("Endi's First Task", "Test login", TaskStatus.TODO, Priority.MEDIUM, LocalDate.now().plusDays(3), Endi)
                ));
            }
        };
    }
}
