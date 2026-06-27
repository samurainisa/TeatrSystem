package ru.teatr.accounts.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AdminUserUpdateRequest {
    @Email(message = "Некорректный email.")
    @Size(max = 254, message = "Максимум 254 символа.")
    private String email;

    @Size(max = 150, message = "Максимум 150 символов.")
    private String firstName;

    @Size(max = 150, message = "Максимум 150 символов.")
    private String lastName;

    @Size(max = 32, message = "Максимум 32 символа.")
    private String phone;

    @NotBlank(message = "role обязателен.")
    private String role;

    private boolean isActive = true;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
}

