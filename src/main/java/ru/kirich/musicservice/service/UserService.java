package ru.kirich.musicservice.service;

import ru.kirich.musicservice.models.entities.User;
import ru.kirich.musicservice.models.dto.UserForm;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<User> allUsers();

    Optional<User> findByUsername(String username);

    User userDetails(String username);

    User addUser(UserForm form);

    User updateUser(String username, UserForm form);

    void removeUser(String username);
}
