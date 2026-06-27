package ru.teatr.accounts;

import java.util.Locale;

public enum UserRole {
    SPECTATOR("spectator"),
    CASHIER("cashier"),
    MANAGER("manager"),
    ADMIN("admin");

    private final String code;

    UserRole(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public String toAuthority() {
        return "ROLE_" + name();
    }

    public static UserRole fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("role is required");
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT);
        for (UserRole r : values()) {
            if (r.code.equals(normalized)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + code);
    }
}

