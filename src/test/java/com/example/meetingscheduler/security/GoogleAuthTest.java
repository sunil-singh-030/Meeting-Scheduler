package com.example.meetingscheduler.security;

import com.example.meetingscheduler.security.dto.AuthResponse;
import com.example.meetingscheduler.security.entity.User;
import com.example.meetingscheduler.security.jwt.JwtUtil;
import com.example.meetingscheduler.security.repository.UserRepository;
import com.example.meetingscheduler.security.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoogleAuthTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void loginWithGoogle_authenticatesExistingUser() {
        String email = "alice.smith@gmail.com";
        String header = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"RS256\"}".getBytes());
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(("{\"email\":\"" + email + "\"}").getBytes());
        String fakeToken = header + "." + payload + ".fakesignature";

        User existingUser = new User(email, "hashedPass", "EMPLOYEE");

        when(userRepository.findByUsername(email)).thenReturn(Optional.of(existingUser));
        when(jwtUtil.generateToken(email)).thenReturn("mock-jwt-token");

        AuthResponse response = authService.loginWithGoogle(fakeToken);

        assertNotNull(response);
        assertEquals(email, response.getUsername());
        assertEquals("EMPLOYEE", response.getRole());
        assertEquals("mock-jwt-token", response.getToken());
    }

    @Test
    void loginWithGoogle_autoRegistersNewUser() {
        String email = "bob.dev@gmail.com";
        String header = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"RS256\"}".getBytes());
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(("{\"email\":\"" + email + "\"}").getBytes());
        String fakeToken = header + "." + payload + ".fakesignature";

        when(userRepository.findByUsername(email)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("hashedPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtUtil.generateToken(email)).thenReturn("mock-jwt-token-bob");

        AuthResponse response = authService.loginWithGoogle(fakeToken);

        assertNotNull(response);
        assertEquals(email, response.getUsername());
        assertEquals("EMPLOYEE", response.getRole());
        assertEquals("mock-jwt-token-bob", response.getToken());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void loginWithGoogle_supportsDirectEmailString() {
        String email = "direct.user@gmail.com";
        User existingUser = new User(email, "hashedPass", "EMPLOYEE");

        when(userRepository.findByUsername(email)).thenReturn(Optional.of(existingUser));
        when(jwtUtil.generateToken(email)).thenReturn("mock-jwt-token-direct");

        AuthResponse response = authService.loginWithGoogle(email);

        assertNotNull(response);
        assertEquals(email, response.getUsername());
        assertEquals("mock-jwt-token-direct", response.getToken());
    }

    @Test
    void loginWithGoogle_throwsExceptionForNullOrBlankToken() {
        assertThrows(IllegalArgumentException.class, () -> authService.loginWithGoogle(null));
        assertThrows(IllegalArgumentException.class, () -> authService.loginWithGoogle("   "));
    }
}
