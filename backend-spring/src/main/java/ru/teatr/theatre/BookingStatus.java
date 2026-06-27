package ru.teatr.theatre;

import java.util.Locale;

public enum BookingStatus {
    PENDING("pending"),
    CONFIRMED("confirmed"),
    CANCELLED("cancelled");

    private final String code;

    BookingStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static BookingStatus fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("status is required");
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT);
        for (BookingStatus s : values()) {
            if (s.code.equals(normalized)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + code);
    }
}

