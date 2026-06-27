package ru.teatr.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    @NotBlank(message = "username обязателен.")
    @Size(max = 150, message = "Максимум 150 символов.")
    private String username;

    @NotBlank(message = "password обязателен.")
    @Size(min = 8, message = "Минимум 8 символов.")
    private String password;

    @NotBlank(message = "password2 обязателен.")
    @Size(min = 8, message = "Минимум 8 символов.")
    private String password2;

    @Email(message = "Некорректный email.")
    @Size(max = 254, message = "Максимум 254 символа.")
    private String email;

    @Size(max = 150, message = "Максимум 150 символов.")
    private String firstName;

    @Size(max = 150, message = "Максимум 150 символов.")
    private String lastName;

    @Size(max = 32, message = "Максимум 32 символа.")
    private String phone;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword2() {
        return password2;
    }

    public void setPassword2(String password2) {
        this.password2 = password2;
    }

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
}

