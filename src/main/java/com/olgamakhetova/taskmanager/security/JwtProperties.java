package com.olgamakhetova.taskmanager.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Настройки JWT ({@code app.jwt.*}): секрет для подписи HS256 (не короче 32 байт) и время жизни токена.
 * Секрет в облаке задаётся переменной окружения {@code JWT_SECRET}.
 */
@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, Duration ttl) {

    public JwtProperties {
        if (secret == null || secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret должен быть не короче 32 байт");
        }
        if (ttl == null) {
            ttl = Duration.ofHours(1);
        }
    }
}
