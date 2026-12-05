package com.olgamakhetova.taskmanager.task;

import com.olgamakhetova.taskmanager.user.User;
import com.olgamakhetova.taskmanager.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверяет репозиторий задач на H2 с реальной схемой из миграции Flyway. */
@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    UserRepository users;

    @Autowired
    TaskRepository tasks;

    /** Задача сохраняется со статусом по умолчанию TODO и находится только у своего владельца. */
    @Test
    void savesTaskAndFindsItOnlyForItsOwner() {
        User owner = users.save(new User("a@example.com", "A", "hash"));
        User other = users.save(new User("b@example.com", "B", "hash"));
        Task task = tasks.save(new Task(owner, "Write plan", null, null, LocalDate.of(2026, 12, 31)));

        assertThat(tasks.findByIdAndUserId(task.getId(), owner.getId())).isPresent();
        assertThat(tasks.findByIdAndUserId(task.getId(), other.getId())).isEmpty();
        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
    }
}
