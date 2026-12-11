
package com.taskmanagement.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.ProjectRequestDto;
import com.taskmanagement.dto.ProjectResponseDto;
import com.taskmanagement.dto.TaskResponseDto;
import com.taskmanagement.entity.Project;
import com.taskmanagement.entity.ProjectStatus;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.entity.User;
import com.taskmanagement.repository.ProjectRepository;
import com.taskmanagement.repository.TaskRepository;
import com.taskmanagement.repository.UserRepository;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskRepository taskRepository) {

        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    // Find logged-in user
    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Validate project dates
    private void validateDates(LocalDate startDate, LocalDate endDate) {

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {

            throw new RuntimeException(
                    "End date cannot be before start date");
        }
    }

    // Convert Project entity to response DTO with progress statistics
    private ProjectResponseDto convertToDto(
            Project project, Long userId) {

        ProjectResponseDto dto = new ProjectResponseDto(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStartDate(),
                project.getEndDate(),
                project.getStatus(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );

        Long projectId = project.getId();

        long totalTasks = taskRepository
                .countByProjectIdAndUserId(projectId, userId);

        long pendingTasks = taskRepository
                .countByProjectIdAndUserIdAndStatus(
                        projectId, userId, TaskStatus.PENDING);

        long inProgressTasks = taskRepository
                .countByProjectIdAndUserIdAndStatus(
                        projectId, userId, TaskStatus.IN_PROGRESS);

        long completedTasks = taskRepository
                .countByProjectIdAndUserIdAndStatus(
                        projectId, userId, TaskStatus.COMPLETED);

        double progressPercentage = totalTasks == 0
                ? 0.0
                : Math.round(
                        (completedTasks * 10000.0) / totalTasks) / 100.0;

        dto.setTotalTasks(totalTasks);
        dto.setPendingTasks(pendingTasks);
        dto.setInProgressTasks(inProgressTasks);
        dto.setCompletedTasks(completedTasks);
        dto.setProgressPercentage(progressPercentage);

        return dto;
    }

    // Find project owned by logged-in user
    private Project findUserProject(Long projectId, Long ownerId) {

        return projectRepository.findByIdAndOwnerId(projectId, ownerId)
                .orElseThrow(() -> new RuntimeException(
                        "Project not found or access denied"));
    }

    // Create project
    @Transactional
    public ProjectResponseDto createProject(
            ProjectRequestDto dto, String email) {

        validateDates(dto.getStartDate(), dto.getEndDate());

        User user = findUser(email);

        Project project = new Project();

        project.setName(dto.getName().trim());
        project.setDescription(dto.getDescription());
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());
        project.setStatus(
                dto.getStatus() != null
                        ? dto.getStatus()
                        : ProjectStatus.PLANNING);
        project.setOwner(user);

        Project savedProject = projectRepository.save(project);

        return convertToDto(savedProject, user.getId());
    }

    // Get all projects of logged-in user
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> getUserProjects(String email) {

        User user = findUser(email);

        return projectRepository
                .findByOwnerIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(project -> convertToDto(project, user.getId()))
                .toList();
    }

    // Get single project
    @Transactional(readOnly = true)
    public ProjectResponseDto getProjectById(
            Long projectId, String email) {

        User user = findUser(email);

        Project project = findUserProject(
                projectId, user.getId());

        return convertToDto(project, user.getId());
    }

    // Update project
    @Transactional
    public ProjectResponseDto updateProject(
            Long projectId,
            ProjectRequestDto dto,
            String email) {

        User user = findUser(email);

        Project project = findUserProject(
                projectId, user.getId());

        validateDates(dto.getStartDate(), dto.getEndDate());

        project.setName(dto.getName().trim());
        project.setDescription(dto.getDescription());
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());

        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }

        Project updatedProject = projectRepository.save(project);

        return convertToDto(updatedProject, user.getId());
    }

    // Delete project
    @Transactional
    public void deleteProject(Long projectId, String email) {

        User user = findUser(email);

        Project project = findUserProject(
                projectId, user.getId());

        projectRepository.delete(project);
    }

    // Search projects by name
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> searchProjects(
            String name, String email) {

        User user = findUser(email);

        return projectRepository
                .findByOwnerIdAndNameContainingIgnoreCase(
                        user.getId(), name)
                .stream()
                .map(project -> convertToDto(project, user.getId()))
                .toList();
    }

    // Filter projects by status
    @Transactional(readOnly = true)
    public List<ProjectResponseDto> filterProjectsByStatus(
            ProjectStatus status, String email) {

        User user = findUser(email);

        return projectRepository
                .findByOwnerIdAndStatus(user.getId(), status)
                .stream()
                .map(project -> convertToDto(project, user.getId()))
                .toList();
    }

    // Get all tasks of a particular project
    @Transactional(readOnly = true)
    public List<TaskResponseDto> getProjectTasks(
            Long projectId, String email) {

        User user = findUser(email);

        Project project = findUserProject(projectId, user.getId());

        return taskRepository
                .findByProjectIdAndUserId(projectId, user.getId())
                .stream()
                .map(task -> new TaskResponseDto(
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getPriority(),
                        task.getStatus(),
                        task.getDueDate(),
                        task.getCreatedAt(),
                        project.getId(),
                        project.getName()
                ))
                .toList();
    }
}
