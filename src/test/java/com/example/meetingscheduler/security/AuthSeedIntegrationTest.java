package com.example.meetingscheduler.security;

import com.example.meetingscheduler.security.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AuthSeedIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSeedDefaultAdminAndEmployeeUsers() {
        assertTrue(userRepository.findByUsername("admin").isPresent());
        assertTrue(userRepository.findByUsername("employee").isPresent());
        assertEquals("ADMIN", userRepository.findByUsername("admin").get().getRole());
        assertEquals("EMPLOYEE", userRepository.findByUsername("employee").get().getRole());
    }
}
