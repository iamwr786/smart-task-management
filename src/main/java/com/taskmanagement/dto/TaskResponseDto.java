
package com.taskmanagement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.taskmanagement.entity.Priority;
import com.taskmanagement.entity.TaskStatus;

public class TaskResponseDto {

    private Long id;
    private String title;
    private String description;
    private Priority priority;
    private TaskStatus status;
    private LocalDate dueDate;
    private LocalDateTime createdAt;

    private Long projectId;
    private String projectName;

    public TaskResponseDto() {
    }

    public TaskResponseDto(Long id, String title, String description,
            Priority priority, TaskStatus status,
            LocalDate dueDate, LocalDateTime createdAt,
            Long projectId, String projectName) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.projectId = projectId;
        this.projectName = projectName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }
}
