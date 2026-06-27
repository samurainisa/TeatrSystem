package ru.teatr.theatre.dto;

import ru.teatr.accounts.UserEntity;
import ru.teatr.theatre.BookingEntity;

public class BookingUserDto {
    private long id;
    private String username;
    private String role;

    public static BookingUserDto from(BookingEntity booking) {
        UserEntity u = booking.getUser();
        BookingUserDto dto = new BookingUserDto();
        dto.id = u.getId();
        dto.username = u.getUsername();
        dto.role = u.getRole() == null ? null : u.getRole().getCode();
        return dto;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }
}

