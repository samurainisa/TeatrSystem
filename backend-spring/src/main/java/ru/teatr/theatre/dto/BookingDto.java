package ru.teatr.theatre.dto;

import java.time.Instant;

import ru.teatr.theatre.BookingEntity;

public class BookingDto {
    private long id;
    private BookingUserDto user;
    private SessionDto session;
    private int quantity;
    private String status;
    private Instant createdAt;
    private Instant confirmedAt;
    private Instant cancelledAt;
    private Instant updatedAt;

    public static BookingDto from(BookingEntity b, SessionDto sessionDto) {
        BookingDto dto = new BookingDto();
        dto.id = b.getId();
        dto.user = BookingUserDto.from(b);
        dto.session = sessionDto;
        dto.quantity = b.getQuantity();
        dto.status = b.getStatus() == null ? null : b.getStatus().getCode();
        dto.createdAt = b.getCreatedAt();
        dto.confirmedAt = b.getConfirmedAt();
        dto.cancelledAt = b.getCancelledAt();
        dto.updatedAt = b.getUpdatedAt();
        return dto;
    }

    public long getId() {
        return id;
    }

    public BookingUserDto getUser() {
        return user;
    }

    public SessionDto getSession() {
        return session;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

