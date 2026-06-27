package ru.teatr.accounts.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class ProfileUpdateRequest {
    @Size(max = 150, message = "Максимум 150 символов.")
    private String firstName;

    @Size(max = 150, message = "Максимум 150 символов.")
    private String lastName;

    @Email(message = "Некорректный email.")
    @Size(max = 254, message = "Максимум 254 символа.")
    private String email;

    @Size(max = 32, message = "Максимум 32 символа.")
    private String phone;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}

