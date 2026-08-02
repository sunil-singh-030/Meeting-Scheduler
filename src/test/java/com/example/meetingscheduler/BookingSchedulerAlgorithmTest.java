package com.example.meetingscheduler;

import com.example.meetingscheduler.algorithm.BookingInterval;
import com.example.meetingscheduler.algorithm.BookingSchedulerAlgorithm;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingSchedulerAlgorithmTest {

    private final BookingSchedulerAlgorithm algorithm = new BookingSchedulerAlgorithm();

    @Test
    void detectsConflictWithAdjacentIntervals() {
        List<BookingInterval> intervals = List.of(
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 10, 0), LocalDateTime.of(2026, 8, 1, 11, 0), "A"),
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 11, 0), LocalDateTime.of(2026, 8, 1, 12, 0), "B")
        );
        assertTrue(algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 10, 30), LocalDateTime.of(2026, 8, 1, 11, 30), intervals));
    }

    @Test
    void allowsNonOverlappingAdjacentIntervals() {
        List<BookingInterval> intervals = List.of(
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 10, 0), LocalDateTime.of(2026, 8, 1, 11, 0), "A")
        );
        assertFalse(algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 11, 0), LocalDateTime.of(2026, 8, 1, 12, 0), intervals));
        assertFalse(algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 9, 0), LocalDateTime.of(2026, 8, 1, 10, 0), intervals));
    }

    @Test
    void doesNotConflictForNestedIntervals() {
        List<BookingInterval> intervals = List.of(
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 9, 0), LocalDateTime.of(2026, 8, 1, 12, 0), "A")
        );
        assertTrue(algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 9, 30), LocalDateTime.of(2026, 8, 1, 10, 30), intervals));
    }

    @Test
    void handlesEmptyInput() {
        assertFalse(algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 9, 0), LocalDateTime.of(2026, 8, 1, 10, 0), new ArrayList<>()));
        assertFalse(algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 9, 0), LocalDateTime.of(2026, 8, 1, 10, 0), null));
    }

    @Test
    void handlesSingleInterval() {
        List<BookingInterval> intervals = List.of(new BookingInterval(LocalDateTime.of(2026, 8, 1, 9, 0), LocalDateTime.of(2026, 8, 1, 10, 0), "A"));
        assertFalse(algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 10, 0), LocalDateTime.of(2026, 8, 1, 11, 0), intervals));
    }

    @Test
    void validatesInvalidTimeRangesInConflictCheck() {
        List<BookingInterval> intervals = List.of(new BookingInterval(LocalDateTime.of(2026, 8, 1, 9, 0), LocalDateTime.of(2026, 8, 1, 10, 0), "A"));
        assertThrows(IllegalArgumentException.class, () -> algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 10, 0), LocalDateTime.of(2026, 8, 1, 9, 0), intervals));
        assertThrows(IllegalArgumentException.class, () -> algorithm.hasConflict(LocalDateTime.of(2026, 8, 1, 10, 0), LocalDateTime.of(2026, 8, 1, 10, 0), intervals));
    }

    @Test
    void suggestsNextSlot() {
        List<BookingInterval> intervals = List.of(
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 14, 0), LocalDateTime.of(2026, 8, 1, 15, 0), "A"),
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 15, 0), LocalDateTime.of(2026, 8, 1, 16, 0), "B")
        );
        BookingInterval slot = algorithm.suggestNextSlot(LocalDateTime.of(2026, 8, 1, 14, 0), 60, intervals);
        assertEquals(LocalDateTime.of(2026, 8, 1, 16, 0), slot.getStart());
    }

    @Test
    void suggestsNextSlotWithEmptyOrNullIntervals() {
        BookingInterval slot = algorithm.suggestNextSlot(LocalDateTime.of(2026, 8, 1, 14, 0), 60, null);
        assertEquals(LocalDateTime.of(2026, 8, 1, 14, 0), slot.getStart());
        assertEquals(LocalDateTime.of(2026, 8, 1, 15, 0), slot.getEnd());
    }

    @Test
    void greedyOptimizerSelectsMaximumCompatibleMeetings() {
        List<BookingInterval> intervals = List.of(
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 1, 0), LocalDateTime.of(2026, 8, 1, 3, 0), "A"),
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 2, 0), LocalDateTime.of(2026, 8, 1, 5, 0), "B"),
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 4, 0), LocalDateTime.of(2026, 8, 1, 6, 0), "C")
        );
        List<BookingInterval> selected = algorithm.optimizeSchedule(intervals);
        assertEquals(2, selected.size());
    }

    @Test
    void greedyOptimizerHandlesEmptyAndIdenticalIntervals() {
        assertTrue(algorithm.optimizeSchedule(null).isEmpty());
        assertTrue(algorithm.optimizeSchedule(Collections.emptyList()).isEmpty());

        List<BookingInterval> identical = List.of(
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 10, 0), LocalDateTime.of(2026, 8, 1, 11, 0), "A"),
                new BookingInterval(LocalDateTime.of(2026, 8, 1, 10, 0), LocalDateTime.of(2026, 8, 1, 11, 0), "B")
        );
        assertEquals(1, algorithm.optimizeSchedule(identical).size());
    }
}
