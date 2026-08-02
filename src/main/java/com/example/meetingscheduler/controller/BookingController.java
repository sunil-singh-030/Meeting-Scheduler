package com.example.meetingscheduler.controller;

import com.example.meetingscheduler.algorithm.BookingInterval;
import com.example.meetingscheduler.dto.AvailabilityResponse;
import com.example.meetingscheduler.dto.BookingRequest;
import com.example.meetingscheduler.dto.BookingResponse;
import com.example.meetingscheduler.dto.RoomRequest;
import com.example.meetingscheduler.dto.RoomResponse;
import com.example.meetingscheduler.dto.ScheduleOptimizationResponse;
import com.example.meetingscheduler.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/rooms")
    public List<RoomResponse> getRooms() {
        return bookingService.getAllRooms();
    }

    @PostMapping("/rooms")
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createRoom(request));
    }

    @DeleteMapping("/rooms/{id}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        bookingService.deleteRoom(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings")
    public List<BookingResponse> getBookings() {
        return bookingService.getAllBookings();
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rooms/{id}/availability")
    public AvailabilityResponse availability(@PathVariable Long id, @RequestParam String date) {
        return bookingService.getAvailability(id, date);
    }

    @GetMapping("/rooms/{id}/next-slot")
    public BookingInterval nextSlot(@PathVariable Long id, @RequestParam LocalDateTime start, @RequestParam long durationMinutes) {
        return bookingService.getNextSlot(id, start, durationMinutes);
    }

    @PostMapping("/schedule/optimize")
    public ScheduleOptimizationResponse optimize(@RequestBody List<BookingRequest> requests) {
        return bookingService.optimizeSchedule(requests);
    }
}
