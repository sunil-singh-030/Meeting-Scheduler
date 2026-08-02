package com.example.meetingscheduler.service;

import com.example.meetingscheduler.algorithm.BookingInterval;
import com.example.meetingscheduler.algorithm.BookingSchedulerAlgorithm;
import com.example.meetingscheduler.dto.AvailabilityResponse;
import com.example.meetingscheduler.dto.BookingRequest;
import com.example.meetingscheduler.dto.BookingResponse;
import com.example.meetingscheduler.dto.RoomRequest;
import com.example.meetingscheduler.dto.RoomResponse;
import com.example.meetingscheduler.dto.ScheduleOptimizationResponse;
import com.example.meetingscheduler.entity.Booking;
import com.example.meetingscheduler.entity.Room;
import com.example.meetingscheduler.exception.BookingConflictException;
import com.example.meetingscheduler.repository.BookingRepository;
import com.example.meetingscheduler.repository.RoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.CannotSerializeTransactionException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final BookingSchedulerAlgorithm algorithm = new BookingSchedulerAlgorithm();

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream().map(RoomResponse::new).toList();
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.findByName(request.getName().trim()).isPresent()) {
            throw new IllegalArgumentException("Room already exists");
        }
        Room room = new Room(request.getName().trim(), request.getCapacity());
        return new RoomResponse(roomRepository.save(room));
    }

    @Transactional
    public void deleteRoom(Long roomId) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new IllegalArgumentException("Room not found"));
        bookingRepository.findByRoom(room).forEach(bookingRepository::delete);
        roomRepository.delete(room);
    }

    public List<BookingResponse> getAllBookings() {
        String currentUsername = getCurrentUsername();
        boolean isAdmin = hasRole("ADMIN");
        if (isAdmin || currentUsername == null) {
            return bookingRepository.findAll().stream().map(BookingResponse::new).toList();
        }
        return bookingRepository.findByBookedBy(currentUsername).stream().map(BookingResponse::new).toList();
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        Room room = roomRepository.findById(request.getRoomId()).orElseThrow(() -> new IllegalArgumentException("Room not found"));
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Meeting title is required");
        }
        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new IllegalArgumentException("Start time and end time are required");
        }
        if (request.getEndTime().isBefore(request.getStartTime()) || request.getEndTime().isEqual(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        if (request.getStartTime().isBefore(LocalDateTime.now()) || request.getEndTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Booking time must be in the future");
        }

        String bookedBy = resolveBookedBy(request.getBookedBy());
        List<Booking> existingBookings = bookingRepository.findByRoomOrderByStartTimeAsc(room);
        List<BookingInterval> intervals = existingBookings.stream()
                .map(booking -> new BookingInterval(booking.getStartTime(), booking.getEndTime(), booking.getTitle()))
                .toList();

        boolean conflict = algorithm.hasConflict(request.getStartTime(), request.getEndTime(), intervals);
        if (conflict) {
            log.warn("Booking failed due to overlap for room {}", room.getName());
            throw new BookingConflictException("Room already booked for selected time.");
        }

        Booking booking = new Booking(room, request.getTitle().trim(), bookedBy, request.getStartTime(), request.getEndTime());
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created for room {} by {}", room.getName(), bookedBy);
        return new BookingResponse(savedBooking);
    }

    @Transactional
    public void deleteBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        String currentUsername = getCurrentUsername();
        boolean isAdmin = hasRole("ADMIN");
        if (!isAdmin && (currentUsername == null || !currentUsername.equals(booking.getBookedBy()))) {
            throw new AccessDeniedException("You can only cancel your own booking");
        }
        bookingRepository.delete(booking);
    }

    public AvailabilityResponse getAvailability(Long roomId, String date) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new IllegalArgumentException("Room not found"));
        LocalDate selectedDate = LocalDate.parse(date);
        LocalDateTime startOfDay = selectedDate.atStartOfDay();
        LocalDateTime endOfDay = selectedDate.atTime(LocalTime.MAX);

        List<Booking> bookings = bookingRepository.findByRoomAndEndTimeGreaterThanAndStartTimeLessThanOrderByStartTimeAsc(room, startOfDay, endOfDay);
        List<BookingResponse> responses = bookings.stream().map(BookingResponse::new).toList();

        List<AvailabilityResponse.TimeSlot> freeSlots = new ArrayList<>();
        LocalDateTime cursor = startOfDay;
        for (Booking booking : bookings) {
            LocalDateTime effectiveStart = booking.getStartTime().isBefore(startOfDay) ? startOfDay : booking.getStartTime();
            LocalDateTime effectiveEnd = booking.getEndTime().isAfter(endOfDay) ? endOfDay : booking.getEndTime();
            if (cursor.isBefore(effectiveStart)) {
                freeSlots.add(new AvailabilityResponse.TimeSlot(cursor, effectiveStart));
            }
            cursor = effectiveEnd.isAfter(cursor) ? effectiveEnd : cursor;
        }
        if (cursor.isBefore(endOfDay)) {
            freeSlots.add(new AvailabilityResponse.TimeSlot(cursor, endOfDay));
        }

        return new AvailabilityResponse(room.getId(), room.getName(), date, responses, freeSlots);
    }

    public BookingInterval getNextSlot(Long roomId, LocalDateTime start, long durationMinutes) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new IllegalArgumentException("Room not found"));
        List<Booking> existingBookings = bookingRepository.findByRoom(room);
        List<BookingInterval> intervals = existingBookings.stream()
                .map(booking -> new BookingInterval(booking.getStartTime(), booking.getEndTime(), booking.getTitle()))
                .toList();
        return algorithm.suggestNextSlot(start, durationMinutes, intervals);
    }

    public ScheduleOptimizationResponse optimizeSchedule(List<BookingRequest> requests) {
        List<BookingInterval> intervals = new ArrayList<>();
        for (BookingRequest request : requests) {
            intervals.add(new BookingInterval(request.getStartTime(), request.getEndTime(), request.getTitle()));
        }
        List<BookingInterval> selected = algorithm.optimizeSchedule(intervals);
        List<BookingRequest> selectedRequests = selected.stream()
                .map(interval -> {
                    BookingRequest bookingRequest = new BookingRequest();
                    bookingRequest.setTitle(interval.getTitle());
                    bookingRequest.setStartTime(interval.getStart());
                    bookingRequest.setEndTime(interval.getEnd());
                    return bookingRequest;
                }).toList();
        return new ScheduleOptimizationResponse(requests, selectedRequests, requests.size(), selected.size(), requests.size() - selected.size(), "O(n log n)");
    }

    private String resolveBookedBy(String requestedBookedBy) {
        String currentUsername = getCurrentUsername();
        if (currentUsername != null && !currentUsername.isBlank()) {
            return currentUsername;
        }
        if (requestedBookedBy != null && !requestedBookedBy.isBlank()) {
            return requestedBookedBy;
        }
        return "system";
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return authentication.getName();
    }

    private boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }
}
