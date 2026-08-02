package com.example.meetingscheduler.dto;

import com.example.meetingscheduler.entity.Room;

public class RoomResponse {
    private Long id;
    private String name;
    private int capacity;

    public RoomResponse(Room room) {
        this.id = room.getId();
        this.name = room.getName();
        this.capacity = room.getCapacity();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }
}
