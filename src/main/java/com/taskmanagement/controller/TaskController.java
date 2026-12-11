
package com.taskmanagement.controller;

import java.util.List;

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

import com.taskmanagement.dto.TaskRequestDto;
import com.taskmanagement.dto.TaskResponseDto;
import com.taskmanagement.entity.Priority;
import com.taskmanagement.entity.TaskStatus;
import com.taskmanagement.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDto> createTask(
            @Valid @RequestBody TaskRequestDto dto,
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.createTask(dto, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponseDto>> getAllTasks(
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.getUserTasks(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDto> getTaskById(
            @PathVariable Long id, Authentication authentication) {

        return ResponseEntity.ok(
                taskService.getTaskById(id, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDto> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDto dto,
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.updateTask(id, dto, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTask(
            @PathVariable Long id, Authentication authentication) {

        taskService.deleteTask(id, authentication.getName());
        return ResponseEntity.ok("Task deleted successfully!");
    }

    @GetMapping("/search")
    public ResponseEntity<List<TaskResponseDto>> searchTasks(
            @RequestParam String keyword, Authentication authentication) {

        return ResponseEntity.ok(
                taskService.searchTasks(authentication.getName(), keyword));
    }

    @GetMapping("/filter/status")
    public ResponseEntity<List<TaskResponseDto>> filterByStatus(
            @RequestParam TaskStatus status, Authentication authentication) {

        return ResponseEntity.ok(
                taskService.filterByStatus(authentication.getName(), status));
    }

    @GetMapping("/filter/priority")
    public ResponseEntity<List<TaskResponseDto>> filterByPriority(
            @RequestParam Priority priority, Authentication authentication) {

        return ResponseEntity.ok(
                taskService.filterByPriority(authentication.getName(), priority));
    }

    @GetMapping("/sort/due-date")
    public ResponseEntity<List<TaskResponseDto>> sortByDueDate(
            Authentication authentication) {

        return ResponseEntity.ok(
                taskService.sortByDueDate(authentication.getName()));
    }
}
