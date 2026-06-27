package ru.teatr.theatre.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PlayUpsertRequest {
    @NotBlank(message = "title обязателен.")
    @Size(max = 200, message = "Максимум 200 символов.")
    private String title;

    @Size(max = 80, message = "Максимум 80 символов.")
    private String genre;

    @Size(max = 20, message = "Максимум 20 символов.")
    private String ageRating;

    @Min(value = 1, message = "duration_minutes должен быть >= 1.")
    private int durationMinutes = 60;

    private String description;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(String ageRating) {
        this.ageRating = ageRating;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

