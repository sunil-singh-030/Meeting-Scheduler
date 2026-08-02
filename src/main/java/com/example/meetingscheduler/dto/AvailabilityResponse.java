package com.example.meetingscheduler.dto;

import java.time.LocalDateTime;
import java.util.List;

public class AvailabilityResponse {
    private Long roomId;
    private String roomName;
    private String date;
    private List<BookingResponse> bookings;
    private List<TimeSlot> freeSlots;

    public AvailabilityResponse(Long roomId, String roomName, String date, List<BookingResponse> bookings, List<TimeSlot> freeSlots) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.date = date;
        this.bookings = bookings;
        this.freeSlots = freeSlots;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getDate() {
        return date;
    }

    public List<BookingResponse> getBookings() {
        return bookings;
    }

    public List<TimeSlot> getFreeSlots() {
        return freeSlots;
    }

    public static class TimeSlot {
        private LocalDateTime start;
        private LocalDateTime end;

        public TimeSlot(LocalDateTime start, LocalDateTime end) {
            this.start = start;
            this.end = end;
        }

        public LocalDateTime getStart() {
            return start;
        }

        public LocalDateTime getEnd() {
            return end;
        }
    }
}
