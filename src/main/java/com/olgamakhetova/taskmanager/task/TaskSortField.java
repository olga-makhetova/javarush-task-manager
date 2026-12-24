package com.olgamakhetova.taskmanager.task;

/** Поля, по которым разрешена сортировка списка задач (защита от сортировки по произвольным полям). */
public enum TaskSortField {
    CREATED_AT("createdAt"),
    DUE_DATE("dueDate"),
    TITLE("title"),
    STATUS("status");

    private final String property;

    TaskSortField(String property) {
        this.property = property;
    }

    public String property() {
        return property;
    }
}
