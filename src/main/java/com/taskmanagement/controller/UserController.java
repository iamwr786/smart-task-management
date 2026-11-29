
package com.taskmanagement.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.taskmanagement.entity.User;
import com.taskmanagement.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // User Registration API
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
         @Valid @RequestBody User user) {

        String result = userService.registerUser(user);

        if (result.equals("Email already registered!")) {
            return ResponseEntity.badRequest().body(result);
        }

        return ResponseEntity.ok(result);
    }

    // User Login API with JWT
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @RequestBody User user) {

        String result = userService.loginUser(
                user.getEmail(),
                user.getPassword());

        if (result.equals("Email not registered!")
                || result.equals("Invalid password!")) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", result));
        }

        return ResponseEntity.ok(
                Map.of(
                        "message", "Login successful!",
                        "token", result));
    }

    // Get Logged-in User Profile
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(
            Authentication authentication) {

        User user = userService.getUserProfile(
                authentication.getName());

        return ResponseEntity.ok(
                Map.of(
                        "id", user.getId(),
                        "fullName", user.getFullName(),
                        "email", user.getEmail(),
                        "createdAt", user.getCreatedAt()));
    }
}
