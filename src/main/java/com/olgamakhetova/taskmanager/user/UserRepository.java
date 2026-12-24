package com.olgamakhetova.taskmanager.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Доступ к таблице пользователей; поиск по email нужен для входа и проверки уникальности. */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
