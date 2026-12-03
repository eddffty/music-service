package ru.kirich.musicservice.models.dto;

import ru.kirich.musicservice.models.enums.UserRoles;

import java.util.List;

public record UserProfileView(String username, String email, String fullName, Integer age, List<UserRoles> roles) {
}
