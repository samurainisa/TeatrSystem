package ru.teatr.auth.dto;

public class AccessResponse {
    private final String access;

    public AccessResponse(String access) {
        this.access = access;
    }

    public String getAccess() {
        return access;
    }
}

