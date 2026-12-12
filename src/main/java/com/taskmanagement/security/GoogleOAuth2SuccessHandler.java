
package com.taskmanagement.security;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.taskmanagement.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GoogleOAuth2SuccessHandler
        implements AuthenticationSuccessHandler {

    private final UserService userService;

    public GoogleOAuth2SuccessHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2User googleUser =
                (OAuth2User) authentication.getPrincipal();

        String email = googleUser.getAttribute("email");
        String fullName = googleUser.getAttribute("name");

        Boolean emailVerified =
                googleUser.getAttribute("email_verified");

        if (email == null || !Boolean.TRUE.equals(emailVerified)) {
            response.sendRedirect("/login?error=google_auth_failed");
            return;
        }

        if (fullName == null || fullName.isBlank()) {
            fullName = email.split("@")[0];
        }

        String token = userService.loginOrRegisterWithGoogle(
                fullName,
                email
        );

        String encodedToken = URLEncoder.encode(
                token,
                StandardCharsets.UTF_8
        );

        response.sendRedirect(
                "/oauth2/success#token=" + encodedToken
        );
    }
}
