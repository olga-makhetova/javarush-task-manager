# Task Manager

REST API на Spring Boot (Java 25, Gradle) для управления личными задачами: регистрация и вход по JWT,
CRUD задач с фильтрацией по статусу и сроку, метрики Actuator, логирование запросов, Docker, CI/CD.

Статус: в разработке.

Демо в облаке: https://javarush-task-manager.onrender.com (бесплатный хостинг, после простоя первый запрос идёт около минуты).

## Локальный запуск

```
./gradlew bootRun        # профиль "dev": H2 в памяти
./gradlew build
```

Нужен JDK 25.

## Запуск в Docker

```
docker compose up --build    # приложение + PostgreSQL, профиль prod, http://localhost:8080
```

Только образ приложения:

```
docker build -t taskmanager .
docker run -p 8080:8080 -e DATABASE_URL=jdbc:postgresql://host/db -e DATABASE_USERNAME=... \
  -e DATABASE_PASSWORD=... -e JWT_SECRET=<не короче 32 символов> taskmanager
```
