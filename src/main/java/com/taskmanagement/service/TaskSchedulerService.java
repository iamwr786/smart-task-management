
package com.taskmanagement.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.repository.TaskRepository;

@Service
public class TaskSchedulerService {

    private static final Logger logger =
            LoggerFactory.getLogger(TaskSchedulerService.class);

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

                logger.warn(
                        "Overdue task detected: {} | Due Date: {}",
                        task.getTitle(),
                        task.getDueDate()
                );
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

                logger.info(
                        "Deadline reminder: {} | Due Tomorrow: {}",
                        task.getTitle(),
                        task.getDueDate()
                );
            }
        }
    }
}
