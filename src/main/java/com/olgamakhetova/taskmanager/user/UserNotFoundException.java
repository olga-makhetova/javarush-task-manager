package com.olgamakhetova.taskmanager.user;

/** Аутентифицированный пользователь не найден в БД (например, удалён после выдачи токена). */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String email) {
        super("Пользователь не найден: " + email);
    }
}
