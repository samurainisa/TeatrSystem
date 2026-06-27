package ru.teatr.theatre.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

import ru.teatr.theatre.TheatreSessionEntity;

public class SessionDto {
    private long id;
    private PlayDto play;
    private HallDto hall;
    private OffsetDateTime startsAt;
    private BigDecimal price;
    private boolean isActive;
    private int reservedSeats;
    private int availableSeats;
    private Instant createdAt;
    private Instant updatedAt;

    public static SessionDto from(TheatreSessionEntity s, int reservedSeats, int availableSeats) {
        SessionDto dto = new SessionDto();
        dto.id = s.getId();
        dto.play = PlayDto.from(s.getPlay());
        dto.hall = HallDto.from(s.getHall());
        dto.startsAt = s.getStartsAt();
        dto.price = s.getPrice();
        dto.isActive = s.isActive();
        dto.reservedSeats = reservedSeats;
        dto.availableSeats = availableSeats;
        dto.createdAt = s.getCreatedAt();
        dto.updatedAt = s.getUpdatedAt();
        return dto;
    }

    public long getId() {
        return id;
    }

    public PlayDto getPlay() {
        return play;
    }

    public HallDto getHall() {
        return hall;
    }

    public OffsetDateTime getStartsAt() {
        return startsAt;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isIsActive() {
        return isActive;
    }

    public int getReservedSeats() {
        return reservedSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

