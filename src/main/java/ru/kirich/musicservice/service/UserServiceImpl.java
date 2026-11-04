package ru.kirich.musicservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kirich.musicservice.models.entities.User;
import ru.kirich.musicservice.models.dto.UserForm;
import ru.kirich.musicservice.repositories.UserRepository;
import ru.kirich.musicservice.service.exceptions.UserAlreadyExistsException;
import ru.kirich.musicservice.service.exceptions.UserNotFoundException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> allUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public User userDetails(String username) {
        return findByUsername(username).orElseThrow(() -> new UserNotFoundException(username));
    }

    @Override
    @Transactional
    public User addUser(UserForm form) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim();
        checkUnique(username, email, null);
        return userRepository.saveAndFlush(new User(username, email, hashPassword(form.getPassword())));
    }

    @Override
    @Transactional
    public User updateUser(String username, UserForm form) {
        User user = userDetails(username);
        String newUsername = form.getUsername().trim();
        String email = form.getEmail().trim();
        checkUnique(newUsername, email, user);
        user.setUsername(newUsername);
        user.setEmail(email);
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            user.setPasswordHash(hashPassword(form.getPassword()));
        }
        return userRepository.saveAndFlush(user);
    }

    @Override
    @Transactional
    public void removeUser(String username) {
        userRepository.delete(userDetails(username));
    }

    private void checkUnique(String username, String email, User current) {
        if ((current == null || !current.getUsername().equals(username)) && userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("username");
        }
        if ((current == null || !current.getEmail().equals(email)) && userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("email");
        }
    }

    private String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 210_000, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return "pbkdf2_sha256$210000$" + Base64.getEncoder().encodeToString(salt)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Не удалось обработать пароль", exception);
        } finally {
            spec.clearPassword();
        }
    }
}
