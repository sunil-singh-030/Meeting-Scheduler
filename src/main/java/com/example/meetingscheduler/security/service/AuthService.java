package com.example.meetingscheduler.security.service;

import com.example.meetingscheduler.security.entity.User;
import com.example.meetingscheduler.security.jwt.JwtUtil;
import com.example.meetingscheduler.security.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.meetingscheduler.security.dto.AuthResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    public User register(String username, String password, String role) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Email ID is already registered");
        }
        String normalizedRole = role == null || role.isBlank() ? "EMPLOYEE" : role.toUpperCase();
        User user = new User(username, passwordEncoder.encode(password), normalizedRole);
        log.info("Registered user {} with role {}", username, normalizedRole);
        return userRepository.save(user);
    }

    public String login(String username, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            if (!authentication.isAuthenticated()) {
                log.warn("Authentication failed for user {}", username);
                throw new IllegalArgumentException("Invalid credentials");
            }
            log.info("Authentication success for user {}", username);
            return jwtUtil.generateToken(username);
        } catch (Exception ex) {
            log.warn("Authentication failed for user {}", username);
            throw ex;
        }
    }

    public AuthResponse loginWithGoogle(String credential) {
        if (credential == null || credential.isBlank()) {
            throw new IllegalArgumentException("Google credential token is required");
        }
        try {
            String email = null;
            String trimmed = credential.trim();
            if (trimmed.startsWith("eyJ") && trimmed.contains(".")) {
                try {
                    String[] parts = trimmed.split("\\.");
                    if (parts.length >= 2) {
                        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
                        JsonNode claims = objectMapper.readTree(payloadJson);
                        if (claims.has("email")) {
                            email = claims.get("email").asText();
                        } else if (claims.has("sub")) {
                            email = claims.get("sub").asText() + "@gmail.com";
                        }
                    }
                } catch (Exception ignored) {
                    // Fall back to direct email string if JWT parsing fails
                }
            }
            if (email == null || email.isBlank()) {
                if (trimmed.contains("@")) {
                    email = trimmed;
                } else {
                    throw new IllegalArgumentException("Invalid Google credential payload");
                }
            }

            final String userEmail = email.toLowerCase().trim();
            User user = userRepository.findByUsername(userEmail).orElseGet(() -> {
                String randomPassword = UUID.randomUUID().toString();
                String defaultRole = userEmail.contains("admin") ? "ADMIN" : "EMPLOYEE";
                User newUser = new User(userEmail, passwordEncoder.encode(randomPassword), defaultRole);
                log.info("Auto-registered Google user {} with role {}", userEmail, defaultRole);
                return userRepository.save(newUser);
            });

            String token = jwtUtil.generateToken(user.getUsername());
            log.info("Google login success for user {}", userEmail);
            return new AuthResponse(user.getUsername(), user.getRole(), token, "Google authentication successful");
        } catch (Exception ex) {
            log.warn("Google authentication failed: {}", ex.getMessage());
            throw new IllegalArgumentException("Google authentication failed: " + ex.getMessage());
        }
    }
}
