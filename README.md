# Task Manager

REST API на Spring Boot (Java 25, Gradle) для управления личными задачами: регистрация и вход по JWT,
CRUD задач с фильтрацией по статусу и сроку, метрики Actuator, логирование запросов, Docker, CI/CD.

Статус: в разработке.

## Локальный запуск

```
./gradlew bootRun        # профиль "dev": H2 в памяти
./gradlew build
```

Нужен JDK 25.
