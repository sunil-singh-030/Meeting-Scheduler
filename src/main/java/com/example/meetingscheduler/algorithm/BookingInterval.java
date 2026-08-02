package com.example.meetingscheduler.algorithm;

import java.time.LocalDateTime;

public class BookingInterval {
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final String title;

    public BookingInterval(LocalDateTime start, LocalDateTime end, String title) {
        this.start = start;
        this.end = end;
        this.title = title;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public String getTitle() {
        return title;
    }
}
