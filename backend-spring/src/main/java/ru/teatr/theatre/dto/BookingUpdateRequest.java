package ru.teatr.theatre.dto;

import jakarta.validation.constraints.Min;

public class BookingUpdateRequest {
    @Min(value = 1, message = "quantity должен быть >= 1.")
    private int quantity;

    private Long sessionId;

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }
}

