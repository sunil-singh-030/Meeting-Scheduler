package com.example.meetingscheduler.integration;

import com.example.meetingscheduler.entity.Booking;
import com.example.meetingscheduler.entity.Room;
import com.example.meetingscheduler.repository.BookingRepository;
import com.example.meetingscheduler.repository.RoomRepository;
import com.example.meetingscheduler.security.entity.User;
import com.example.meetingscheduler.security.jwt.JwtUtil;
import com.example.meetingscheduler.security.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        roomRepository.deleteAll();
        userRepository.deleteAll();

        User admin = new User("admin", passwordEncoder.encode("password"), "ADMIN");
        User employee = new User("employee", passwordEncoder.encode("password"), "EMPLOYEE");
        userRepository.save(admin);
        userRepository.save(employee);

        Room room = new Room("Alpha", 8);
        room = roomRepository.save(room);

        Booking booking = new Booking(room, "Standup", "employee", LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0), LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0));
        bookingRepository.save(booking);
    }

    @Test
    void adminCanListBookings() throws Exception {
        String token = jwtUtil.generateToken("admin");
        mockMvc.perform(get("/api/bookings")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void employeeCanCreateBooking() throws Exception {
        String token = jwtUtil.generateToken("employee");
        Room room = roomRepository.findAll().get(0);
        String payload = "{\"roomId\":" + room.getId() + ",\"title\":\"Design\",\"bookedBy\":\"employee\",\"startTime\":\"2026-08-10T10:00:00\",\"endTime\":\"2026-08-10T11:00:00\"}";

        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Design"));
    }
}
