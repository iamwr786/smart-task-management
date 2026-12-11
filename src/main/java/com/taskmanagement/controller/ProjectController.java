
package com.taskmanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.dto.ProjectRequestDto;
import com.taskmanagement.dto.ProjectResponseDto;
import com.taskmanagement.dto.TaskResponseDto;
import com.taskmanagement.entity.ProjectStatus;
import com.taskmanagement.service.ProjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // Create project
    @PostMapping
    public ResponseEntity<ProjectResponseDto> createProject(
            @Valid @RequestBody ProjectRequestDto dto,
            Authentication authentication) {

        ProjectResponseDto response = projectService.createProject(
                dto, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all user's projects
    @GetMapping
    public ResponseEntity<List<ProjectResponseDto>> getUserProjects(
            Authentication authentication) {

        return ResponseEntity.ok(
                projectService.getUserProjects(authentication.getName()));
    }

    // Get project by ID
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDto> getProjectById(
            @PathVariable Long projectId,
            Authentication authentication) {

        return ResponseEntity.ok(
                projectService.getProjectById(
                        projectId, authentication.getName()));
    }

    // Get all tasks of a particular project
    @GetMapping("/{projectId}/tasks")
    public ResponseEntity<List<TaskResponseDto>> getProjectTasks(
            @PathVariable Long projectId,
            Authentication authentication) {

        return ResponseEntity.ok(
                projectService.getProjectTasks(
                        projectId, authentication.getName()));
    }

    // Update project
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDto> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequestDto dto,
            Authentication authentication) {

        return ResponseEntity.ok(
                projectService.updateProject(
                        projectId, dto, authentication.getName()));
    }

    // Delete project
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId,
            Authentication authentication) {

        projectService.deleteProject(
                projectId, authentication.getName());

        return ResponseEntity.noContent().build();
    }

    // Search projects
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDto>> searchProjects(
            @RequestParam String name,
            Authentication authentication) {

        return ResponseEntity.ok(
                projectService.searchProjects(
                        name, authentication.getName()));
    }

    // Filter projects by status
    @GetMapping("/filter")
    public ResponseEntity<List<ProjectResponseDto>> filterProjects(
            @RequestParam ProjectStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                projectService.filterProjectsByStatus(
                        status, authentication.getName()));
    }
}
