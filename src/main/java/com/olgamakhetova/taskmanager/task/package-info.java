/**
 * Модуль задач: сущность {@link com.olgamakhetova.taskmanager.task.Task} со статусом
 * {@link com.olgamakhetova.taskmanager.task.TaskStatus}, сроком выполнения и владельцем.
 * Каждая задача принадлежит одному пользователю; доступ к чужим задачам исключается
 * поиском с учётом владельца ({@code findByIdAndUserId}).
 */
package com.olgamakhetova.taskmanager.task;
