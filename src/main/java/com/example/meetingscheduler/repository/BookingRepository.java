package com.example.meetingscheduler.repository;

import com.example.meetingscheduler.entity.Booking;
import com.example.meetingscheduler.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByRoom(Room room);

    List<Booking> findByRoomOrderByStartTimeAsc(Room room);

    List<Booking> findByBookedBy(String bookedBy);

    List<Booking> findByRoomAndStartTimeBetween(Room room, LocalDateTime start, LocalDateTime end);

    List<Booking> findByRoomAndEndTimeGreaterThanAndStartTimeLessThanOrderByStartTimeAsc(Room room, LocalDateTime start, LocalDateTime end);

    List<Booking> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
}
