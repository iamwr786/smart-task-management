
package com.taskmanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.taskmanagement.dto.TaskResponseDto;
import com.taskmanagement.entity.Priority;
import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.entity.User;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
            UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    private TaskResponseDto convertToDto(Task task) {
        return new TaskResponseDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.getCreatedAt());
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Task findTaskById(Long taskId, String email) {
        User user = findUser(email);

        return taskRepository.findById(taskId)
                .filter(task -> task.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    public TaskResponseDto createTask(Task task, String email) {
        User user = findUser(email);
        task.setUser(user);

        return convertToDto(taskRepository.save(task));
    }

    public List<TaskResponseDto> getUserTasks(String email) {
        User user = findUser(email);

        return taskRepository.findByUserId(user.getId())
                .stream().map(this::convertToDto).toList();
    }

    public TaskResponseDto getTaskById(Long taskId, String email) {
        return convertToDto(findTaskById(taskId, email));
    }

    public TaskResponseDto updateTask(Long taskId, Task updatedTask, String email) {
        Task existingTask = findTaskById(taskId, email);

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setPriority(updatedTask.getPriority());
        existingTask.setStatus(updatedTask.getStatus());
        existingTask.setDueDate(updatedTask.getDueDate());

        return convertToDto(taskRepository.save(existingTask));
    }

    public void deleteTask(Long taskId, String email) {
        taskRepository.delete(findTaskById(taskId, email));
    }

    // Search tasks by title
    public List<TaskResponseDto> searchTasks(String email, String keyword) {
        User user = findUser(email);

        return taskRepository
                .findByUserIdAndTitleContainingIgnoreCase(user.getId(), keyword)
                .stream().map(this::convertToDto).toList();
    }

    // Filter tasks by status
    public List<TaskResponseDto> filterByStatus(String email, TaskStatus status) {
        User user = findUser(email);

        return taskRepository.findByUserIdAndStatus(user.getId(), status)
                .stream().map(this::convertToDto).toList();
    }

    // Filter tasks by priority
    public List<TaskResponseDto> filterByPriority(String email, Priority priority) {
        User user = findUser(email);

        return taskRepository.findByUserIdAndPriority(user.getId(), priority)
                .stream().map(this::convertToDto).toList();
    }

    // Sort tasks by due date
    public List<TaskResponseDto> sortByDueDate(String email) {
        User user = findUser(email);

        return taskRepository.findByUserIdOrderByDueDateAsc(user.getId())
                .stream().map(this::convertToDto).toList();
    }
}
