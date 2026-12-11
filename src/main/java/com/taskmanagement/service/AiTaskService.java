
package com.taskmanagement.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.dto.AiTaskResponseDto;

@Service
public class AiTaskService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiTaskResponseDto generateTask(String prompt) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new RuntimeException("Gemini API key is missing.");
        }

        String instruction = """
                Generate one useful project management task
                based on this user request: %s

                Return only valid JSON in this exact format:
                {
                  "title": "Task title",
                  "description": "Task description",
                  "priority": "LOW, MEDIUM or HIGH"
                }

                Do not include Markdown or explanations.
                """.formatted(prompt);

        List<String> models = List.of(
                "gemini-3.8-flash",
                "gemini-3.5-flash-lite"
        );

        StringBuilder errors = new StringBuilder();

        for (String model : models) {
            try {
                return callGemini(model, instruction);

            } catch (Exception e) {
                errors.append(model)
                        .append(": ")
                        .append(e.getMessage())
                        .append(" | ");

                System.err.println(
                        "Gemini model " + model + " failed. Trying fallback model..."
                );
            }
        }

        throw new RuntimeException(
                "All Gemini models failed. Details: " + errors
        );
    }

    private AiTaskResponseDto callGemini(
            String model,
            String instruction) throws Exception {

        Map<String, Object> requestBody = Map.of(
                "contents", new Object[] {
                        Map.of(
                                "parts", new Object[] {
                                        Map.of("text", instruction)
                                }
                        )
                },
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "temperature", 0.3
                )
        );

        String response = restClient.post()
                .uri("https://generativelanguage.googleapis.com/v1beta/models/"
                        + model + ":generateContent")
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        JsonNode root = objectMapper.readTree(response);

        String generatedText = root.path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text")
                .asText();

        if (generatedText.isBlank()) {
            throw new RuntimeException(
                    "Gemini returned an empty response."
            );
        }

        JsonNode taskJson = objectMapper.readTree(generatedText);

        String title = taskJson.path("title").asText();
        String description = taskJson.path("description").asText();
        String priority = taskJson.path("priority").asText()
                .toUpperCase();

        if (title.isBlank() || description.isBlank()) {
            throw new RuntimeException(
                    "AI generated incomplete task details."
            );
        }

        if (!priority.equals("LOW")
                && !priority.equals("MEDIUM")
                && !priority.equals("HIGH")) {
            priority = "MEDIUM";
        }

        return new AiTaskResponseDto(
                title,
                description,
                priority
        );
    }
}
