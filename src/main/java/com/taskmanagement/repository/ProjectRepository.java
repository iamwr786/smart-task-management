
package com.taskmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.taskmanagement.entity.Project;
import com.taskmanagement.entity.ProjectStatus;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Get all projects of a particular user
    List<Project> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    // Find a project belonging to a particular user
    Optional<Project> findByIdAndOwnerId(Long projectId, Long ownerId);

    // Search projects by name
    List<Project> findByOwnerIdAndNameContainingIgnoreCase(
            Long ownerId, String name);

    // Filter projects by status
    List<Project> findByOwnerIdAndStatus(
            Long ownerId, ProjectStatus status);

    // Count user's projects
    long countByOwnerId(Long ownerId);
}
