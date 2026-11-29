
package com.taskmanagement.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.taskmanagement.dto.DashboardResponseDto;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.entity.User;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;

@Service
public class DashboardService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public DashboardService(TaskRepository taskRepository,
            UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public DashboardResponseDto getDashboard(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Long userId = user.getId();

        long totalTasks =
                taskRepository.countByUserId(userId);

        long pendingTasks =
                taskRepository.countByUserIdAndStatus(
                        userId, TaskStatus.PENDING);

        long inProgressTasks =
                taskRepository.countByUserIdAndStatus(
                        userId, TaskStatus.IN_PROGRESS);

        long completedTasks =
                taskRepository.countByUserIdAndStatus(
                        userId, TaskStatus.COMPLETED);

        long overdueTasks =
                taskRepository.findByUserId(userId)
                        .stream()
                        .filter(task ->
                                task.getDueDate() != null
                                && task.getDueDate().isBefore(LocalDate.now())
                                && task.getStatus() != TaskStatus.COMPLETED)
                        .count();

        return new DashboardResponseDto(
                totalTasks,
                pendingTasks,
                inProgressTasks,
                completedTasks,
                overdueTasks
        );
    }
}
