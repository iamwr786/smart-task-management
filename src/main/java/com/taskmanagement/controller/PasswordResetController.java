
package com.taskmanagement.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.service.PasswordResetService;

@RestController
@RequestMapping("/api/users")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(
            PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    // Request password reset email
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @RequestBody Map<String, String> request) {

        String email = request.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email is required!"));
        }

        passwordResetService.requestPasswordReset(
                email.trim().toLowerCase());

        return ResponseEntity.ok(
                Map.of("message",
                        "If an account exists with this email, a password reset link will be sent."));
    }

    // Reset password using token
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody Map<String, String> request) {

        String token = request.get("token");
        String newPassword = request.get("newPassword");

        if (token == null || token.isBlank()
                || newPassword == null || newPassword.length() < 6) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Valid token and password of at least 6 characters are required!"));
        }

        boolean success = passwordResetService.resetPassword(
                token, newPassword);

        if (!success) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Reset link is invalid or expired. Please request a new one."));
        }

        return ResponseEntity.ok(
                Map.of("message",
                        "Password reset successfully! You can now login."));
    }
}
