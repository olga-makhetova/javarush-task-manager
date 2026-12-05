package com.olgamakhetova.taskmanager.auth;

import jakarta.validation.constraints.NotBlank;

/** Тело запроса входа. */
public record LoginRequest(
        @NotBlank(message = "Email обязателен") String email,
        @NotBlank(message = "Пароль обязателен") String password) {
}
