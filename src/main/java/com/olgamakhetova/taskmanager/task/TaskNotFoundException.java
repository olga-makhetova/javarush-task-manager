package com.olgamakhetova.taskmanager.task;

/** Задача не найдена среди задач текущего пользователя (в том числе если она чужая). */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Задача не найдена: " + id);
    }
}
