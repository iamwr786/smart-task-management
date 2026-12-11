
package com.taskmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.taskmanagement.entity.Priority;
import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserId(Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, TaskStatus status);

    List<Task> findByUserIdAndTitleContainingIgnoreCase(
            Long userId, String title);

    List<Task> findByUserIdAndStatus(
            Long userId, TaskStatus status);

    List<Task> findByUserIdAndPriority(
            Long userId, Priority priority);

    List<Task> findByUserIdOrderByDueDateAsc(Long userId);

    // Get all tasks of a particular project for a specific user
    List<Task> findByProjectIdAndUserId(Long projectId, Long userId);

    // Count all tasks in a project
    long countByProjectIdAndUserId(Long projectId, Long userId);

    // Count tasks by status in a project
    long countByProjectIdAndUserIdAndStatus(
            Long projectId, Long userId, TaskStatus status);
}
