package com.olgamakhetova.taskmanager.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Тело запроса на создание и обновление задачи. Если статус не указан, при создании используется TODO. */
public record TaskRequest(
        @NotBlank(message = "Название обязательно")
        @Size(max = 200, message = "Название не длиннее 200 символов")
        String title,

        @Size(max = 2000, message = "Описание не длиннее 2000 символов")
        String description,

        TaskStatus status,

        LocalDate dueDate) {
}
