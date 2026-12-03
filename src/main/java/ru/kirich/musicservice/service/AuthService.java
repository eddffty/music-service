package ru.kirich.musicservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kirich.musicservice.models.dto.UserProfileView;
import ru.kirich.musicservice.models.dto.UserRegistrationDto;
import ru.kirich.musicservice.models.entities.Role;
import ru.kirich.musicservice.models.entities.User;
import ru.kirich.musicservice.models.enums.UserRoles;
import ru.kirich.musicservice.repositories.RoleRepository;
import ru.kirich.musicservice.repositories.UserRepository;
import ru.kirich.musicservice.service.exceptions.RegistrationConflictException;
import ru.kirich.musicservice.service.exceptions.UserAlreadyExistsException;
import ru.kirich.musicservice.service.exceptions.UserNotFoundException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(UserRegistrationDto form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new RegistrationConflictException("confirmPassword", "Пароли не совпадают");
        }
        createAccount(form, UserRoles.USER);
    }

    @Transactional
    public void bootstrapAdmin(UserRegistrationDto form) {
        if (userRepository.existsByUsernameIgnoreCase(normalize(form.getUsername()))) {
            return;
        }
        createAccount(form, UserRoles.ADMIN);
    }

    @Transactional(readOnly = true)
    public UserProfileView getProfile(UUID id, String username) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(username));
        return new UserProfileView(user.getUsername(), user.getEmail(), user.getFullName(), user.getAge(),
                user.getRoles().stream().map(Role::getName).sorted().toList());
    }

    private void createAccount(UserRegistrationDto form, UserRoles roleName) {
        if (form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegistrationConflictException("password", "Пароль должен занимать не более 72 байт");
        }

        String username = normalize(form.getUsername());
        String email = normalize(form.getEmail());
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new UserAlreadyExistsException("username");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("email");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Отсутствует роль " + roleName));
        User user = new User(username, passwordEncoder.encode(form.getPassword()),
                form.getFullName().strip(), form.getAge(), email);
        user.getRoles().add(role);
        userRepository.saveAndFlush(user);
    }

    private String normalize(String value) {
        return value.strip().toLowerCase(Locale.ROOT);
    }
}
