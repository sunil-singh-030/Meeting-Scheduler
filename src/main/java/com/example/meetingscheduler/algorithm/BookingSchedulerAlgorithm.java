package com.example.meetingscheduler.algorithm;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookingSchedulerAlgorithm {

    public boolean hasConflict(LocalDateTime start, LocalDateTime end, List<BookingInterval> existingIntervals) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        if (existingIntervals == null || existingIntervals.isEmpty()) {
            return false;
        }

        List<BookingInterval> sorted = new ArrayList<>(existingIntervals);
        sorted.sort((a, b) -> a.getStart().compareTo(b.getStart()));

        int insertionIndex = findInsertionIndex(sorted, start);

        // Binary search finds the best insertion point in O(log n).
        // We compare with immediate neighbors to detect conflicts efficiently.
        if (insertionIndex > 0) {
            BookingInterval previous = sorted.get(insertionIndex - 1);
            if (isOverlapping(previous, start, end)) {
                return true;
            }
        }

        if (insertionIndex < sorted.size()) {
            BookingInterval next = sorted.get(insertionIndex);
            return isOverlapping(next, start, end);
        }

        return false;
    }

    public BookingInterval suggestNextSlot(LocalDateTime requestedStart, long durationMinutes, List<BookingInterval> existingIntervals) {
        if (requestedStart == null) {
            requestedStart = LocalDateTime.now();
        }
        if (durationMinutes <= 0) {
            durationMinutes = 30;
        }
        List<BookingInterval> sorted = (existingIntervals == null || existingIntervals.isEmpty())
                ? Collections.emptyList()
                : new ArrayList<>(existingIntervals);

        if (!sorted.isEmpty()) {
            sorted.sort((a, b) -> a.getStart().compareTo(b.getStart()));
        }

        LocalDateTime candidateStart = requestedStart;
        LocalDateTime candidateEnd = candidateStart.plusMinutes(durationMinutes);

        while (true) {
            boolean conflict = false;
            for (BookingInterval interval : sorted) {
                if (isOverlapping(interval, candidateStart, candidateEnd)) {
                    conflict = true;
                    candidateStart = interval.getEnd();
                    candidateEnd = candidateStart.plusMinutes(durationMinutes);
                    break;
                }
            }
            if (!conflict) {
                return new BookingInterval(candidateStart, candidateEnd, "Suggested slot");
            }
        }
    }

    public List<BookingInterval> optimizeSchedule(List<BookingInterval> intervals) {
        if (intervals == null || intervals.isEmpty()) {
            return Collections.emptyList();
        }

        List<BookingInterval> validIntervals = intervals.stream()
                .filter(i -> i != null && i.getStart() != null && i.getEnd() != null && i.getStart().isBefore(i.getEnd()))
                .toList();

        if (validIntervals.isEmpty()) {
            return Collections.emptyList();
        }

        List<BookingInterval> sorted = new ArrayList<>(validIntervals);
        sorted.sort((a, b) -> {
            int byEnd = a.getEnd().compareTo(b.getEnd());
            return byEnd != 0 ? byEnd : a.getStart().compareTo(b.getStart());
        });

        List<BookingInterval> selected = new ArrayList<>();
        LocalDateTime lastSelectedEnd = null;

        for (BookingInterval interval : sorted) {
            if (lastSelectedEnd == null || !interval.getStart().isBefore(lastSelectedEnd)) {
                selected.add(interval);
                lastSelectedEnd = interval.getEnd();
            }
        }

        return selected;
    }

    private int findInsertionIndex(List<BookingInterval> sorted, LocalDateTime start) {
        int low = 0;
        int high = sorted.size();

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (sorted.get(mid).getStart().compareTo(start) < 0) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    private boolean isOverlapping(BookingInterval interval, LocalDateTime candidateStart, LocalDateTime candidateEnd) {
        return interval.getStart().isBefore(candidateEnd) && candidateStart.isBefore(interval.getEnd());
    }
}
