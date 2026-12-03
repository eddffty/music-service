package ru.kirich.musicservice.config;

import jakarta.validation.Validator;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import ru.kirich.musicservice.models.dto.UserRegistrationDto;
import ru.kirich.musicservice.service.AuthService;

@Configuration
@ConditionalOnProperty(name = "app.bootstrap.admin.enabled", havingValue = "true")
public class AdminBootstrap {

    @Bean
    ApplicationRunner bootstrapAdmin(Environment env, Validator validator, AuthService authService) {
        return args -> {
            UserRegistrationDto form = new UserRegistrationDto();
            form.setUsername(env.getProperty("app.bootstrap.admin.username"));
            form.setEmail(env.getProperty("app.bootstrap.admin.email"));
            form.setFullName(env.getProperty("app.bootstrap.admin.full-name"));
            form.setAge(env.getProperty("app.bootstrap.admin.age", Integer.class));
            form.setPassword(env.getProperty("app.bootstrap.admin.password"));
            form.setConfirmPassword(form.getPassword());
            if (!validator.validate(form).isEmpty()) {
                throw new IllegalStateException("Проверьте параметры APP_BOOTSTRAP_ADMIN_*");
            }
            authService.bootstrapAdmin(form);
        };
    }
}
