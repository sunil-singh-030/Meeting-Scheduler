package com.example.meetingscheduler.controller;

import com.example.meetingscheduler.dto.BookingRequest;
import com.example.meetingscheduler.entity.Room;
import com.example.meetingscheduler.repository.BookingRepository;
import com.example.meetingscheduler.repository.RoomRepository;
import com.example.meetingscheduler.security.entity.User;
import com.example.meetingscheduler.security.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerIntegrationTest {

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

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        roomRepository.deleteAll();
        userRepository.deleteAll();

        userRepository.save(new User("employee", passwordEncoder.encode("password"), "EMPLOYEE"));
        userRepository.save(new User("admin", passwordEncoder.encode("adminpass"), "ADMIN"));
    }

    @Test
    void loginAndBookingFlowWorksForEmployee() throws Exception {
        Room room = roomRepository.save(new Room("Alpha", 8));

        String loginPayload = "{\"username\":\"employee\",\"password\":\"password\"}";
        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn().getResponse().getContentAsString();

        JsonNode loginJson = objectMapper.readTree(loginResponse);
        String token = loginJson.get("token").asText();

        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setRoomId(room.getId());
        bookingRequest.setTitle("Design review");
        bookingRequest.setBookedBy("employee");
        bookingRequest.setStartTime(java.time.LocalDateTime.of(2030, 8, 10, 10, 0));
        bookingRequest.setEndTime(java.time.LocalDateTime.of(2030, 8, 10, 11, 0));

        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Design review")));

        mockMvc.perform(get("/api/bookings")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void adminCanDeleteBooking() throws Exception {
        Room room = roomRepository.save(new Room("Alpha", 8));
        var booking = bookingRepository.save(new com.example.meetingscheduler.entity.Booking(room, "Demo", "employee",
                java.time.LocalDateTime.of(2030, 8, 10, 10, 0), java.time.LocalDateTime.of(2030, 8, 10, 11, 0)));

        String loginPayload = "{\"username\":\"admin\",\"password\":\"adminpass\"}";
        String loginResponse = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode loginJson = objectMapper.readTree(loginResponse);
        String token = loginJson.get("token").asText();

        mockMvc.perform(delete("/api/bookings/{id}", booking.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }
}
