package ru.teatr.theatre.dto;

import java.time.Instant;

import ru.teatr.theatre.HallEntity;

public class HallDto {
    private long id;
    private String name;
    private int seats;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;

    public static HallDto from(HallEntity h) {
        HallDto dto = new HallDto();
        dto.id = h.getId();
        dto.name = h.getName();
        dto.seats = h.getSeats();
        dto.description = h.getDescription();
        dto.createdAt = h.getCreatedAt();
        dto.updatedAt = h.getUpdatedAt();
        return dto;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSeats() {
        return seats;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

