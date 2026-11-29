
package com.taskmanagement.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        // Handle Validation Errors
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, String>> handleValidationException(
                        MethodArgumentNotValidException exception) {

                String errorMessage = exception.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(error -> error.getDefaultMessage())
                                .collect(Collectors.joining(", "));

                return ResponseEntity.badRequest()
                                .body(Map.of(
                                                "error", errorMessage,
                                                "status", "400"));
        }

        // Handle Resource Not Found
        @ExceptionHandler(RuntimeException.class)
        public ResponseEntity<Map<String, String>> handleRuntimeException(
                        RuntimeException exception) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Map.of(
                                                "error", exception.getMessage(),
                                                "status", "404"));
        }

        // Handle Other Unexpected Exceptions
        @ExceptionHandler(Exception.class)
        public ResponseEntity<Map<String, String>> handleGeneralException(
                        Exception exception) {

                //exception.printStackTrace();

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Map.of(
                                                "error", "Something went wrong!",
                                                "status", "500"));
        }
}
