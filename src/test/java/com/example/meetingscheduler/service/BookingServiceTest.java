package com.example.meetingscheduler.service;

import com.example.meetingscheduler.dto.BookingRequest;
import com.example.meetingscheduler.entity.Booking;
import com.example.meetingscheduler.entity.Room;
import com.example.meetingscheduler.exception.BookingConflictException;
import com.example.meetingscheduler.repository.BookingRepository;
import com.example.meetingscheduler.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void createBooking_succeedsWhenNoConflictExists() {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("employee", null, "ROLE_EMPLOYEE"));
        Room room = new Room("Alpha", 8);
        room.setId(1L);
        BookingRequest request = new BookingRequest();
        request.setRoomId(1L);
        request.setTitle("Design Sync");
        request.setBookedBy("employee");
        request.setStartTime(LocalDateTime.of(2026, 8, 10, 10, 0));
        request.setEndTime(LocalDateTime.of(2026, 8, 10, 11, 0));

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(bookingRepository.findByRoomOrderByStartTimeAsc(room)).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = bookingService.createBooking(request);

        assertEquals("Design Sync", response.getTitle());
        assertEquals("employee", response.getBookedBy());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void createBooking_throwsConflictExceptionWhenRoomIsAlreadyBooked() {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("employee", null, "ROLE_EMPLOYEE"));
        Room room = new Room("Alpha", 8);
        room.setId(1L);
        BookingRequest request = new BookingRequest();
        request.setRoomId(1L);
        request.setTitle("Design Sync");
        request.setBookedBy("employee");
        request.setStartTime(LocalDateTime.of(2026, 8, 10, 10, 0));
        request.setEndTime(LocalDateTime.of(2026, 8, 10, 11, 0));

        Booking existing = new Booking(room, "Standup", "manager", LocalDateTime.of(2026, 8, 10, 9, 0), LocalDateTime.of(2026, 8, 10, 10, 30));

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(bookingRepository.findByRoomOrderByStartTimeAsc(room)).thenReturn(List.of(existing));

        assertThrows(BookingConflictException.class, () -> bookingService.createBooking(request));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void createBooking_throwsIllegalArgumentExceptionWhenRoomDoesNotExist() {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("employee", null, "ROLE_EMPLOYEE"));
        BookingRequest request = new BookingRequest();
        request.setRoomId(99L);
        request.setTitle("Design Sync");
        request.setBookedBy("employee");
        request.setStartTime(LocalDateTime.of(2026, 8, 10, 10, 0));
        request.setEndTime(LocalDateTime.of(2026, 8, 10, 11, 0));

        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> bookingService.createBooking(request));
    }

    @Test
    void createBooking_rejectsPastDates() {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("employee", null, "ROLE_EMPLOYEE"));
        Room room = new Room("Alpha", 8);
        room.setId(1L);
        BookingRequest request = new BookingRequest();
        request.setRoomId(1L);
        request.setTitle("Design Sync");
        request.setBookedBy("employee");
        request.setStartTime(LocalDateTime.of(2020, 8, 10, 10, 0));
        request.setEndTime(LocalDateTime.of(2020, 8, 10, 11, 0));

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));

        assertThrows(IllegalArgumentException.class, () -> bookingService.createBooking(request));
    }
}
