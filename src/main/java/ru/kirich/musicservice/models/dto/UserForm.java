package ru.kirich.musicservice.models.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public class UserForm {

    @NotBlank(message = "Укажите имя пользователя")
    @Size(max = 100)
    @Pattern(regexp = "(?i)(?!(?:add|login|logout|profile|register)$)[a-z0-9._-]+",
            message = "Укажите допустимое имя из букв латиницы, цифр, точки, дефиса или подчёркивания")
    private String username;

    @NotBlank(message = "Укажите email")
    @Email(message = "Укажите корректный email")
    @Size(max = 254)
    private String email;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
