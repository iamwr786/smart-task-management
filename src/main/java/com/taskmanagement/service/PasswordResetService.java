
package com.taskmanagement.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.entity.PasswordResetToken;
import com.taskmanagement.repository.PasswordResetTokenRepository;
import com.taskmanagement.repository.UserRepository;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String appBaseUrl;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender,
            @Value("${app.base-url}") String appBaseUrl) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.appBaseUrl = appBaseUrl;
    }

    @Transactional
    public void requestPasswordReset(String email) {

        if (email == null || email.isBlank()) {
            return;
        }

        var user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElse(null);

        if (user == null) {
            return;
        }

        tokenRepository.deleteByUserId(user.getId());

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String hashedToken = hashToken(rawToken);

        PasswordResetToken resetToken =
                new PasswordResetToken(
                        hashedToken,
                        user,
                        LocalDateTime.now().plusMinutes(15)
                );

        tokenRepository.save(resetToken);

        String resetLink = appBaseUrl
                + "/reset-password?token=" + rawToken;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(user.getEmail());
        message.setSubject("TaskFlow - Password Reset");

        message.setText(
                "Hello " + user.getFullName() + ",\n\n"
                + "We received a request to reset your TaskFlow password.\n\n"
                + "Click the link below to reset your password:\n"
                + resetLink + "\n\n"
                + "This link expires in 15 minutes and can only be used once.\n\n"
                + "If you did not request this, please ignore this email.\n\n"
                + "Team TaskFlow"
        );

        mailSender.send(message);
    }

    @Transactional
    public boolean resetPassword(
            String rawToken,
            String newPassword) {

        if (rawToken == null
                || rawToken.length() != 43
                || newPassword == null
                || newPassword.isBlank()) {

            return false;
        }

        String hashedToken = hashToken(rawToken);

        PasswordResetToken resetToken =
                tokenRepository.findByTokenForUpdate(hashedToken)
                        .orElse(null);

        if (resetToken == null
                || resetToken.isUsed()
                || !resetToken.getExpiryDate()
                        .isAfter(LocalDateTime.now())) {

            return false;
        }

        var user = resetToken.getUser();

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));

        // Invalidate all previously generated JWT tokens
        user.incrementTokenVersion();

        userRepository.save(user);

        // Mark reset token as used
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        return true;
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to hash password reset token",
                    exception
            );
        }
    }
}
