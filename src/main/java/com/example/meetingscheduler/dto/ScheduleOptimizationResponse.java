package com.example.meetingscheduler.dto;

import java.util.List;

public class ScheduleOptimizationResponse {
    private List<BookingRequest> originalRequests;
    private List<BookingRequest> selectedMeetings;
    private int totalMeetings;
    private int accepted;
    private int rejected;
    private String complexity;

    public ScheduleOptimizationResponse(List<BookingRequest> originalRequests, List<BookingRequest> selectedMeetings,
                                        int totalMeetings, int accepted, int rejected, String complexity) {
        this.originalRequests = originalRequests;
        this.selectedMeetings = selectedMeetings;
        this.totalMeetings = totalMeetings;
        this.accepted = accepted;
        this.rejected = rejected;
        this.complexity = complexity;
    }

    public List<BookingRequest> getOriginalRequests() {
        return originalRequests;
    }

    public List<BookingRequest> getSelectedMeetings() {
        return selectedMeetings;
    }

    public int getTotalMeetings() {
        return totalMeetings;
    }

    public int getAccepted() {
        return accepted;
    }

    public int getRejected() {
        return rejected;
    }

    public String getComplexity() {
        return complexity;
    }
}
