package com.olgamakhetova.taskmanager.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

/**
 * Настройки JWT ({@code app.jwt.*}): секрет для подписи HS256 (не короче 32 байт) и время жизни токена.
 * <p>
 * Секрет задаётся переменной окружения {@code JWT_SECRET} и в репозитории не хранится. Если секрет не задан,
 * приложение не запустится — кроме режима разработки, где включён {@code generate-secret-if-missing}:
 * тогда при каждом запуске создаётся случайный секрет (выданные ранее токены после перезапуска недействительны).
 */
@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, Duration ttl, boolean generateSecretIfMissing) {

    private static final Logger log = LoggerFactory.getLogger(JwtProperties.class);
    private static final int MIN_SECRET_BYTES = 32;

    public JwtProperties {
        if ((secret == null || secret.isBlank()) && generateSecretIfMissing) {
            secret = randomSecret();
            log.warn("app.jwt.secret не задан: создан случайный секрет на время работы приложения");
        }
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("app.jwt.secret (JWT_SECRET) должен быть не короче 32 байт");
        }
        if (ttl == null) {
            ttl = Duration.ofHours(1);
        }
    }

    private static String randomSecret() {
        byte[] bytes = new byte[MIN_SECRET_BYTES];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
