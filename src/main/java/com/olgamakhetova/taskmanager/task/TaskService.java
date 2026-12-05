package com.olgamakhetova.taskmanager.task;

import com.olgamakhetova.taskmanager.user.User;
import com.olgamakhetova.taskmanager.user.UserNotFoundException;
import com.olgamakhetova.taskmanager.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Бизнес-логика задач. Все операции выполняются от имени пользователя (по email)
 * и видят только его задачи; чужая задача считается ненайденной.
 */
@Service
@Transactional
public class TaskService {

    private final TaskRepository tasks;
    private final UserRepository users;

    public TaskService(TaskRepository tasks, UserRepository users) {
        this.tasks = tasks;
        this.users = users;
    }

    public TaskResponse create(String email, TaskRequest request) {
        User owner = findUser(email);
        Task task = new Task(owner, request.title(), request.description(), request.status(), request.dueDate());
        return TaskResponse.from(tasks.save(task));
    }

    /** Список задач пользователя с необязательными фильтрами по статусу и диапазону сроков. */
    @Transactional(readOnly = true)
    public Page<TaskResponse> list(String email, TaskStatus status, LocalDate dueFrom, LocalDate dueTo,
                                   Pageable pageable) {
        Specification<Task> spec = Specification
                .where(TaskSpecifications.ownedBy(findUser(email).getId()))
                .and(TaskSpecifications.hasStatus(status))
                .and(TaskSpecifications.dueFrom(dueFrom))
                .and(TaskSpecifications.dueTo(dueTo));
        return tasks.findAll(spec, pageable).map(TaskResponse::from);
    }

    @Transactional(readOnly = true)
    public TaskResponse get(String email, Long id) {
        return TaskResponse.from(findOwnTask(email, id));
    }

    /** Обновляет задачу; если статус в запросе не указан, прежний сохраняется. */
    public TaskResponse update(String email, Long id, TaskRequest request) {
        Task task = findOwnTask(email, id);
        task.update(request.title(), request.description(),
                request.status() != null ? request.status() : task.getStatus(), request.dueDate());
        return TaskResponse.from(task);
    }

    public void delete(String email, Long id) {
        tasks.delete(findOwnTask(email, id));
    }

    private User findUser(String email) {
        return users.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
    }

    private Task findOwnTask(String email, Long id) {
        return tasks.findByIdAndUserId(id, findUser(email).getId()).orElseThrow(() -> new TaskNotFoundException(id));
    }
}
