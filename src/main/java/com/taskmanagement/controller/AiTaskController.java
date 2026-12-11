
package com.taskmanagement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.dto.AiTaskRequestDto;
import com.taskmanagement.dto.AiTaskResponseDto;
import com.taskmanagement.service.AiTaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai")
public class AiTaskController {

    private final AiTaskService aiTaskService;

    public AiTaskController(AiTaskService aiTaskService) {
        this.aiTaskService = aiTaskService;
    }

    @PostMapping("/generate-task")
    public ResponseEntity<AiTaskResponseDto> generateTask(
            @Valid @RequestBody AiTaskRequestDto request) {

        AiTaskResponseDto response =
                aiTaskService.generateTask(request.getPrompt());

        return ResponseEntity.ok(response);
    }
}
