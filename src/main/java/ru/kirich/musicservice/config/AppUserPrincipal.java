package ru.kirich.musicservice.config;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.UUID;

public class AppUserPrincipal extends User {

    private final UUID userId;

    public AppUserPrincipal(ru.kirich.musicservice.models.entities.User user) {
        super(user.getUsername(), user.getPassword(), user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().name()))
                .toList());
        this.userId = user.getId();
    }

    public UUID getUserId() {
        return userId;
    }
}
