package com.olgamakhetova.taskmanager.security;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверяет правила для секрета JWT: он обязателен, не короче 32 байт и создаётся сам только по явному разрешению. */
class JwtPropertiesTest {

    private static final String VALID_SECRET = "0123456789abcdef0123456789abcdef";

    @Test
    void acceptsLongEnoughSecret() {
        JwtProperties properties = new JwtProperties(VALID_SECRET, null, false);

        assertThat(properties.secret()).isEqualTo(VALID_SECRET);
        assertThat(properties.ttl()).isEqualTo(Duration.ofHours(1));
    }

    @Test
    void rejectsMissingOrShortSecretByDefault() {
        assertThatThrownBy(() -> new JwtProperties(null, null, false)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new JwtProperties("", null, false)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new JwtProperties("short", null, false)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void generatesDifferentSecretsWhenAllowed() {
        JwtProperties first = new JwtProperties("", null, true);
        JwtProperties second = new JwtProperties(null, null, true);

        assertThat(first.secret()).hasSizeGreaterThanOrEqualTo(32).isNotEqualTo(second.secret());
    }

    @Test
    void generationDoesNotReplaceTooShortSecret() {
        assertThatThrownBy(() -> new JwtProperties("short", null, true)).isInstanceOf(IllegalStateException.class);
    }
}
