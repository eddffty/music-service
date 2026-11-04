package ru.kirich.musicservice.service.exceptions;

public class UserAlreadyExistsException extends RuntimeException {
    private final String field;

    public UserAlreadyExistsException(String field) {
        super(field.equals("username") ? "Имя пользователя уже занято" : "Email уже используется");
        this.field = field;
    }

    public String getField() { return field; }
}
