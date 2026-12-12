
package com.taskmanagement.service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.entity.User;
import com.taskmanagement.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // User Registration
    @Transactional
    public String registerUser(User user) {

        String email = user.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            return "Email already registered!";
        }

        user.setEmail(email);

        String encodedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(encodedPassword);

        userRepository.save(user);

        return "User registered successfully!";
    }

    // User Login with JWT
    @Transactional(readOnly = true)
    public String loginUser(String email, String password) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElse(null);

        if (user == null) {
            return "Email not registered!";
        }

        if (!passwordEncoder.matches(
                password, user.getPassword())) {

            return "Invalid password!";
        }

        return jwtService.generateToken(user);
    }

    // Google OAuth: Find or Register User
    @Transactional
    public String loginOrRegisterWithGoogle(
            String fullName, String email) {

        String normalizedEmail = email.trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseGet(() -> {

                    User newUser = new User();

                    newUser.setFullName(fullName);
                    newUser.setEmail(normalizedEmail);

                    // Google users do not need a local password.
                    String randomPassword =
                            UUID.randomUUID().toString();

                    newUser.setPassword(
                            passwordEncoder.encode(randomPassword)
                    );

                    return userRepository.save(newUser);
                });

        return jwtService.generateToken(user);
    }

    // Get User Profile
    @Transactional(readOnly = true)
    public User getUserProfile(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
}
