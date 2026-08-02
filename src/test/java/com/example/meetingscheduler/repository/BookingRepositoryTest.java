package com.example.meetingscheduler.repository;

import com.example.meetingscheduler.entity.Booking;
import com.example.meetingscheduler.entity.Room;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Test
    void findByRoomAndStartTimeBetween_returnsBookingsWithinWindow() {
        Room room = roomRepository.save(new Room("Alpha", 8));
        bookingRepository.save(new Booking(room, "Standup", "employee", LocalDateTime.of(2026, 8, 10, 9, 0), LocalDateTime.of(2026, 8, 10, 10, 0)));
        bookingRepository.save(new Booking(room, "Design", "employee", LocalDateTime.of(2026, 8, 10, 11, 0), LocalDateTime.of(2026, 8, 10, 12, 0)));

        List<Booking> bookings = bookingRepository.findByRoomAndStartTimeBetween(room,
                LocalDateTime.of(2026, 8, 10, 8, 0),
                LocalDateTime.of(2026, 8, 10, 10, 30));

        assertEquals(1, bookings.size());
        assertEquals("Standup", bookings.get(0).getTitle());
    }
}
