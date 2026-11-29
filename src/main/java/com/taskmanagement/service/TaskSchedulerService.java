
package com.taskmanagement.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.repository.TaskRepository;

@Service

public class TaskSchedulerService {

    private final TaskRepository taskRepository;

    public TaskSchedulerService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void checkOverdueTasks() {

        List<Task> tasks = taskRepository.findAll();

        for (Task task : tasks) {

            if (task.getDueDate() != null
                    && task.getDueDate().isBefore(LocalDate.now())
                    && task.getStatus() != TaskStatus.COMPLETED) {

                System.out.println(
                        "OVERDUE TASK: " + task.getTitle()
                                + " | Due Date: " + task.getDueDate());
            }
        }
    }

    @Scheduled(cron = "0 0 9 * * *")
    public void sendDeadlineReminders() {

        LocalDate tomorrow = LocalDate.now().plusDays(1);

        List<Task> tasks = taskRepository.findAll();

        for (Task task : tasks) {

            if (task.getDueDate() != null
                    && task.getDueDate().isEqual(tomorrow)
                    && task.getStatus() != TaskStatus.COMPLETED) {

                System.out.println(
                        "DEADLINE REMINDER: " + task.getTitle()
                                + " | Due Tomorrow: " + task.getDueDate());
            }
        }
    }
}
