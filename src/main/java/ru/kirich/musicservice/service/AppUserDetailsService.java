package ru.kirich.musicservice.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.kirich.musicservice.config.AppUserPrincipal;
import ru.kirich.musicservice.repositories.UserRepository;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .filter(user -> user.getPassword() != null)
                .map(AppUserPrincipal::new)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Пользователь не найден")
                );
    }
}
