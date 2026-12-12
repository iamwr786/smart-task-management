
package com.taskmanagement.service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
    public String registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            return "Email already registered!";
        }

        String encodedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(encodedPassword);

        userRepository.save(user);

        return "User registered successfully!";
    }

    // User Login with JWT
    public String loginUser(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null) {
            return "Email not registered!";
        }

        if (!passwordEncoder.matches(
                password, user.getPassword())) {

            return "Invalid password!";
        }

        return jwtService.generateToken(user.getEmail());
    }

    // Google OAuth: Find or Register User
    public String loginOrRegisterWithGoogle(
            String fullName, String email) {

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {

                    User newUser = new User();

                    newUser.setFullName(fullName);
                    newUser.setEmail(email);

                    // Google users do not need a local password.
                    String randomPassword = UUID.randomUUID().toString();
                    newUser.setPassword(
                            passwordEncoder.encode(randomPassword)
                    );

                    return userRepository.save(newUser);
                });

        return jwtService.generateToken(user.getEmail());
    }

    // Get User Profile
    public User getUserProfile(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
}
