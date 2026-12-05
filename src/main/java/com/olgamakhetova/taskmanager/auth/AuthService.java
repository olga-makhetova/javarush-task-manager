package com.olgamakhetova.taskmanager.auth;

import com.olgamakhetova.taskmanager.security.JwtService;
import com.olgamakhetova.taskmanager.user.User;
import com.olgamakhetova.taskmanager.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Регистрация и вход. Email приводится к нижнему регистру, пароль хранится только в виде BCrypt-хеша. */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwt) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwt = jwt;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }
        User user = users.save(new User(email, request.name().trim(), passwordEncoder.encode(request.password())));
        return jwt.issue(user);
    }

    /** Одинаковая ошибка для неизвестного email и неверного пароля, чтобы не раскрывать, кто зарегистрирован. */
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = users.findByEmail(normalize(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Неверный email или пароль"));
        return jwt.issue(user);
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
