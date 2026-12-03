package ru.kirich.musicservice.web;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.kirich.musicservice.config.AppUserPrincipal;
import ru.kirich.musicservice.models.dto.UserRegistrationDto;
import ru.kirich.musicservice.service.AuthService;
import ru.kirich.musicservice.service.exceptions.RegistrationConflictException;
import ru.kirich.musicservice.service.exceptions.UserAlreadyExistsException;

@Controller
@RequestMapping("/users")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String registrationForm(Model model) {
        model.addAttribute("registration", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registration") UserRegistrationDto form,
                           BindingResult errors, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "register";
        }
        try {
            authService.register(form);
        } catch (RegistrationConflictException exception) {
            errors.rejectValue(exception.getField(), "registration.password", exception.getMessage());
            return "register";
        } catch (UserAlreadyExistsException exception) {
            errors.rejectValue(exception.getField(), "registration.conflict", exception.getMessage());
            return "register";
        } catch (DataIntegrityViolationException exception) {
            errors.reject("registration.conflict", "Учётная запись не создана. Проверьте имя и email");
            return "register";
        }
        redirect.addFlashAttribute("successMessage", "Учётная запись создана. Теперь войдите.");
        return "redirect:/users/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        model.addAttribute("profile", authService.getProfile(principal.getUserId(), principal.getUsername()));
        return "profile";
    }
}
