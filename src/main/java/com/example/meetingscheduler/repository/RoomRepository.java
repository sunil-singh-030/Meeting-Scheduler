package com.example.meetingscheduler.repository;

import com.example.meetingscheduler.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Room> findById(Long id);
}
