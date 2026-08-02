package com.example.meetingscheduler.dto;

import com.example.meetingscheduler.entity.Booking;

import java.time.LocalDateTime;

public class BookingResponse {
    private Long id;
    private Long roomId;
    private String roomName;
    private String title;
    private String bookedBy;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public BookingResponse(Booking booking) {
        this.id = booking.getId();
        this.roomId = booking.getRoom().getId();
        this.roomName = booking.getRoom().getName();
        this.title = booking.getTitle();
        this.bookedBy = booking.getBookedBy();
        this.startTime = booking.getStartTime();
        this.endTime = booking.getEndTime();
    }

    public Long getId() {
        return id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getTitle() {
        return title;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}
