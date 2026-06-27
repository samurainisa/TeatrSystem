package ru.teatr.accounts.dto;

import java.time.Instant;

import ru.teatr.accounts.UserEntity;

public class ProfileDto {
    private long id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String role;
    private Instant dateJoined;
    private Instant lastLogin;

    public static ProfileDto from(UserEntity u) {
        ProfileDto dto = new ProfileDto();
        dto.id = u.getId();
        dto.username = u.getUsername();
        dto.firstName = u.getFirstName();
        dto.lastName = u.getLastName();
        dto.email = u.getEmail();
        dto.phone = u.getPhone();
        dto.role = u.getRole() == null ? null : u.getRole().getCode();
        dto.dateJoined = u.getDateJoined();
        dto.lastLogin = u.getLastLogin();
        return dto;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }

    public Instant getDateJoined() {
        return dateJoined;
    }

    public Instant getLastLogin() {
        return lastLogin;
    }
}

