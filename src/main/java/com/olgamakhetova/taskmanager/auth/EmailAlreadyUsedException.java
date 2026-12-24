package com.olgamakhetova.taskmanager.auth;

/** Пользователь с таким email уже зарегистрирован. */
public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("Email уже зарегистрирован: " + email);
    }
}
