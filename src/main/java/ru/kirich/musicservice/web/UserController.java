package ru.kirich.musicservice.web;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.kirich.musicservice.models.dto.UserForm;
import ru.kirich.musicservice.models.entities.User;
import ru.kirich.musicservice.service.UserService;
import ru.kirich.musicservice.service.exceptions.UserAlreadyExistsException;

@Controller
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) { this.userService = userService; }

    @ModelAttribute("userModel")
    public UserForm userForm() { return new UserForm(); }

    @GetMapping
    public String allUsers(Model model) {
        model.addAttribute("userInfos", userService.allUsers());
        return "user-all";
    }

    @GetMapping("/{username}")
    public String userDetails(@PathVariable String username, Model model) {
        model.addAttribute("userDetails", userService.userDetails(username));
        return "user-details";
    }

    @GetMapping("/add")
    public String addUserForm(Model model) {
        prepareForm(model, false, null);
        return "user-add";
    }

    @PostMapping
    public String addUser(@Valid @ModelAttribute("userModel") UserForm form,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        validatePassword(form, bindingResult, true);
        if (bindingResult.hasErrors()) {
            prepareForm(model, false, null);
            return "user-add";
        }
        try {
            userService.addUser(form);
        } catch (UserAlreadyExistsException exception) {
            bindingResult.rejectValue(exception.getField(), "duplicate", exception.getMessage());
            prepareForm(model, false, null);
            return "user-add";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.reject("integrity", "Данные не сохранены. Проверьте имя и email");
            prepareForm(model, false, null);
            return "user-add";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Пользователь успешно добавлен");
        return "redirect:/users";
    }

    @GetMapping("/{username}/edit")
    public String editUserForm(@PathVariable String username, Model model) {
        User user = userService.userDetails(username);
        UserForm form = new UserForm();
        form.setUsername(user.getUsername());
        form.setEmail(user.getEmail());
        model.addAttribute("userModel", form);
        prepareForm(model, true, username);
        return "user-add";
    }

    @PostMapping("/{username}")
    public String updateUser(@PathVariable String username,
                             @Valid @ModelAttribute("userModel") UserForm form,
                             BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        validatePassword(form, bindingResult, false);
        if (bindingResult.hasErrors()) {
            prepareForm(model, true, username);
            return "user-add";
        }
        try {
            userService.updateUser(username, form);
        } catch (UserAlreadyExistsException exception) {
            bindingResult.rejectValue(exception.getField(), "duplicate", exception.getMessage());
            prepareForm(model, true, username);
            return "user-add";
        } catch (DataIntegrityViolationException exception) {
            bindingResult.reject("integrity", "Изменения не сохранены. Проверьте имя и email");
            prepareForm(model, true, username);
            return "user-add";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Пользователь успешно изменён");
        redirectAttributes.addAttribute("username", form.getUsername().trim());
        return "redirect:/users/{username}";
    }

    @PostMapping("/{username}/delete")
    public String deleteUser(@PathVariable String username, RedirectAttributes redirectAttributes) {
        userService.removeUser(username);
        redirectAttributes.addFlashAttribute("successMessage", "Пользователь удалён");
        return "redirect:/users";
    }

    private void validatePassword(UserForm form, BindingResult bindingResult, boolean required) {
        String password = form.getPassword();
        if (required && (password == null || password.isBlank())) {
            bindingResult.rejectValue("password", "required", "Укажите пароль");
        } else if (password != null && !password.isBlank() && password.length() < 8) {
            bindingResult.rejectValue("password", "length", "Пароль должен содержать не менее 8 символов");
        }
    }

    private void prepareForm(Model model, boolean editing, String originalUsername) {
        model.addAttribute("editing", editing);
        model.addAttribute("originalUsername", originalUsername);
        model.addAttribute("formHeading", editing ? "Изменение пользователя" : "Новый пользователь");
        model.addAttribute("submitLabel", editing ? "Сохранить изменения" : "Создать пользователя");
    }
}
