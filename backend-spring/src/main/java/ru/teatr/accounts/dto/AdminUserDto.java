package ru.teatr.accounts.dto;

import java.time.Instant;

import ru.teatr.accounts.UserEntity;

public class AdminUserDto {
    private long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String role;
    private boolean isActive;
    private Instant dateJoined;

    public static AdminUserDto from(UserEntity u) {
        AdminUserDto dto = new AdminUserDto();
        dto.id = u.getId();
        dto.username = u.getUsername();
        dto.email = u.getEmail();
        dto.firstName = u.getFirstName();
        dto.lastName = u.getLastName();
        dto.phone = u.getPhone();
        dto.role = u.getRole() == null ? null : u.getRole().getCode();
        dto.isActive = u.isActive();
        dto.dateJoined = u.getDateJoined();
        return dto;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }

    public boolean isIsActive() {
        return isActive;
    }

    public Instant getDateJoined() {
        return dateJoined;
    }
}

