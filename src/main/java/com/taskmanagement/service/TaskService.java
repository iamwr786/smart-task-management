
package com.taskmanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.TaskRequestDto;
import com.taskmanagement.dto.TaskResponseDto;
import com.taskmanagement.entity.Priority;
import com.taskmanagement.entity.Project;
import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.entity.User;
import com.taskmanagement.repository.ProjectRepository;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository,
            UserRepository userRepository,
            ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    private TaskResponseDto convertToDto(Task task) {

        Long projectId = task.getProject() != null
                ? task.getProject().getId() : null;

        String projectName = task.getProject() != null
                ? task.getProject().getName() : null;

        return new TaskResponseDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.getCreatedAt(),
                projectId,
                projectName);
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

    private Project findUserProject(Long projectId, Long userId) {
        return projectRepository.findByIdAndOwnerId(projectId, userId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
    }

    public TaskResponseDto createTask(TaskRequestDto dto, String email) {

        User user = findUser(email);

        Task task = new Task();
        task.setTitle(dto.getTitle().trim());
        task.setDescription(dto.getDescription());
        task.setPriority(dto.getPriority());
        task.setStatus(dto.getStatus());
        task.setDueDate(dto.getDueDate());
        task.setUser(user);

        if (dto.getProjectId() != null) {
            Project project = findUserProject(dto.getProjectId(), user.getId());
            task.setProject(project);
        }

        return convertToDto(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> getUserTasks(String email) {
        User user = findUser(email);

        return taskRepository.findByUserId(user.getId())
                .stream().map(this::convertToDto).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponseDto getTaskById(Long taskId, String email) {
        return convertToDto(findTaskById(taskId, email));
    }

    public TaskResponseDto updateTask(Long taskId,
            TaskRequestDto dto, String email) {

        Task existingTask = findTaskById(taskId, email);
        User user = findUser(email);

        existingTask.setTitle(dto.getTitle().trim());
        existingTask.setDescription(dto.getDescription());
        existingTask.setPriority(dto.getPriority());
        existingTask.setStatus(dto.getStatus());
        existingTask.setDueDate(dto.getDueDate());

        if (dto.getProjectId() != null) {
            Project project = findUserProject(dto.getProjectId(), user.getId());
            existingTask.setProject(project);
        } else {
            existingTask.setProject(null);
        }

        return convertToDto(taskRepository.save(existingTask));
    }

    public void deleteTask(Long taskId, String email) {
        taskRepository.delete(findTaskById(taskId, email));
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> searchTasks(String email, String keyword) {
        User user = findUser(email);

        return taskRepository
                .findByUserIdAndTitleContainingIgnoreCase(user.getId(), keyword)
                .stream().map(this::convertToDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> filterByStatus(String email, TaskStatus status) {
        User user = findUser(email);

        return taskRepository.findByUserIdAndStatus(user.getId(), status)
                .stream().map(this::convertToDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> filterByPriority(String email, Priority priority) {
        User user = findUser(email);

        return taskRepository.findByUserIdAndPriority(user.getId(), priority)
                .stream().map(this::convertToDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDto> sortByDueDate(String email) {
        User user = findUser(email);

        return taskRepository.findByUserIdOrderByDueDateAsc(user.getId())
                .stream().map(this::convertToDto).toList();
    }
}
