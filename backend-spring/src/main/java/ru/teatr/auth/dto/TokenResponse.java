package ru.teatr.auth.dto;

import ru.teatr.accounts.dto.ProfileDto;

public class TokenResponse {
    private final String refresh;
    private final String access;
    private final ProfileDto user;

    public TokenResponse(String refresh, String access, ProfileDto user) {
        this.refresh = refresh;
        this.access = access;
        this.user = user;
    }

    public String getRefresh() {
        return refresh;
    }

    public String getAccess() {
        return access;
    }

    public ProfileDto getUser() {
        return user;
    }
}

