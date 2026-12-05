package com.olgamakhetova.taskmanager.auth;

/** Ответ на вход и регистрацию: токен для заголовка {@code Authorization: Bearer ...} и время жизни в секундах. */
public record TokenResponse(String token, String tokenType, long expiresIn) {

    public static TokenResponse bearer(String token, long expiresIn) {
        return new TokenResponse(token, "Bearer", expiresIn);
    }
}
