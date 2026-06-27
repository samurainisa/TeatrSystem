package ru.teatr.theatre.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookingCreateRequest {
    @NotNull(message = "session_id обязателен.")
    private Long sessionId;

    @Min(value = 1, message = "quantity должен быть >= 1.")
    private int quantity;

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}

