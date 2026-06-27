package ru.teatr.theatre.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class HallUpsertRequest {
    @NotBlank(message = "name обязателен.")
    @Size(max = 120, message = "Максимум 120 символов.")
    private String name;

    @Min(value = 1, message = "seats должен быть >= 1.")
    private int seats;

    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

