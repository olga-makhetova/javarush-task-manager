package com.olgamakhetova.taskmanager.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/** Доступ к таблице задач; фильтрация строится через {@code JpaSpecificationExecutor}. */
public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {

    /** Ищет задачу только среди задач указанного пользователя — чужая задача не будет найдена. */
    Optional<Task> findByIdAndUserId(Long id, Long userId);
}
