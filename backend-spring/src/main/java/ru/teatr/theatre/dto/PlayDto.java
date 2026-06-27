package ru.teatr.theatre.dto;

import java.time.Instant;

import ru.teatr.theatre.PlayEntity;

public class PlayDto {
    private long id;
    private String title;
    private String genre;
    private String ageRating;
    private int durationMinutes;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;

    public static PlayDto from(PlayEntity p) {
        PlayDto dto = new PlayDto();
        dto.id = p.getId();
        dto.title = p.getTitle();
        dto.genre = p.getGenre();
        dto.ageRating = p.getAgeRating();
        dto.durationMinutes = p.getDurationMinutes();
        dto.description = p.getDescription();
        dto.createdAt = p.getCreatedAt();
        dto.updatedAt = p.getUpdatedAt();
        return dto;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getAgeRating() {
        return ageRating;
    }

    public int getDurationMinutes() {
        return durationMinutes;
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

