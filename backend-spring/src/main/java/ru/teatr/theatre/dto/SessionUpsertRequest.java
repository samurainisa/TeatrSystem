package ru.teatr.theatre.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;

public class SessionUpsertRequest {
    @NotNull(message = "play_id обязателен.")
    private Long playId;

    @NotNull(message = "hall_id обязателен.")
    private Long hallId;

    @NotNull(message = "starts_at обязателен.")
    private OffsetDateTime startsAt;

    @NotNull(message = "price обязателен.")
    private BigDecimal price;

    private boolean isActive = true;

    public Long getPlayId() {
        return playId;
    }

    public void setPlayId(Long playId) {
        this.playId = playId;
    }

    public Long getHallId() {
        return hallId;
    }

    public void setHallId(Long hallId) {
        this.hallId = hallId;
    }

    public OffsetDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(OffsetDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
}

