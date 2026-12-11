
package com.taskmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AiTaskRequestDto {

    @NotBlank(message = "Prompt is required")
    @Size(max = 1000, message = "Prompt cannot exceed 1000 characters")
    private String prompt;

    public AiTaskRequestDto() {
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
