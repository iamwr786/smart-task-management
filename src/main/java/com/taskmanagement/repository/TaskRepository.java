
package com.taskmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.taskmanagement.entity.Task;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.entity.Priority;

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
}
