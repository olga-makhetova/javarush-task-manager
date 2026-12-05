package com.olgamakhetova.taskmanager.task;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/** Условия отбора задач; собираются через {@code and(...)}, незаданные фильтры (null) превращаются в условие «всегда истина». */
final class TaskSpecifications {

    private static final Specification<Task> ALWAYS = (root, query, cb) -> cb.conjunction();

    private TaskSpecifications() {
    }

    static Specification<Task> ownedBy(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    static Specification<Task> hasStatus(TaskStatus status) {
        return status == null ? ALWAYS : (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    /** Срок не раньше указанной даты (включительно). */
    static Specification<Task> dueFrom(LocalDate from) {
        return from == null ? ALWAYS : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dueDate"), from);
    }

    /** Срок не позже указанной даты (включительно). */
    static Specification<Task> dueTo(LocalDate to) {
        return to == null ? ALWAYS : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("dueDate"), to);
    }
}
