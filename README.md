# Task Manager

REST API для управления личными задачами. Финальный проект модуля «Spring» (JavaRush).

Пользователь регистрируется, входит в систему и ведёт свой список задач: название, описание, статус и срок
выполнения. Задачи можно фильтровать по статусу и срокам, сортировать и просматривать постранично.
Данные каждого пользователя изолированы: чужие задачи недоступны.

**Демо в облаке:** https://javarush-task-manager.onrender.com
(бесплатный хостинг: после простоя первый запрос может идти около минуты, пока сервис просыпается).

## Возможности и требования

| Требование | Как реализовано |
|---|---|
| Регистрация и вход | `POST /api/auth/register`, `POST /api/auth/login`, токен JWT |
| CRUD задач | `/api/tasks` |
| Фильтрация по статусу и срокам | параметры `status`, `dueFrom`, `dueTo` |
| Защита API | Spring Security, JWT (HS256), пользователь видит только свои задачи |
| Метрики состояния | Spring Boot Actuator: `health`, `info`, `metrics` |
| Логирование каждого запроса | фильтр пишет метод, путь, код ответа, время и пользователя |
| БД для большого числа задач | индексы по `(user_id, status)` и `(user_id, due_date)`, постраничный вывод |
| Масштабируемость и отказоустойчивость | приложение без состояния (токены вместо сессий), настройка через переменные окружения, проверка здоровья |
| Автоматическая сборка и деплой | GitHub Actions + Docker + Render |

## Технологии

Java 25, Spring Boot 4.2 (Web MVC, Data JPA, Security с OAuth2 Resource Server, Validation, Actuator),
Flyway, PostgreSQL (в облаке — Neon), H2 для локальной разработки, Gradle, Docker.

## Структура проекта

Монолитное приложение, разделённое на модули-пакеты `com.olgamakhetova.taskmanager`:

| Пакет | Назначение |
|---|---|
| `user` | сущность пользователя, роли, репозиторий |
| `task` | сущность задачи, сервис, REST-контроллер, фильтрация |
| `auth` | регистрация и вход, выдача токена |
| `security` | настройка Spring Security, JWT, логирование запросов |
| `common` | общая обработка ошибок и постраничный ответ |

Слои внутри модуля: контроллер → сервис → репозиторий → база данных. Схема БД — в миграциях Flyway
(`src/main/resources/db/migration`).

## API

Все запросы и ответы — JSON. Всё, кроме `/api/auth/**` и `/actuator/health`, требует заголовок
`Authorization: Bearer <токен>`. Токен действует 1 час.

### Регистрация и вход

```
POST /api/auth/register   {"name": "Анна", "email": "user@example.com", "password": "password123"}
POST /api/auth/login      {"email": "user@example.com", "password": "password123"}
```

Ответ (код 201 при регистрации, 200 при входе): `{"token": "...", "tokenType": "Bearer", "expiresIn": 3600}`.
Пароль — от 8 до 72 символов; email приводится к нижнему регистру.

### Задачи

| Метод | Путь | Действие | Успех |
|---|---|---|---|
| GET | `/api/tasks` | список с фильтрами и разбивкой | 200 |
| GET | `/api/tasks/{id}` | одна задача | 200 |
| POST | `/api/tasks` | создать | 201 |
| PUT | `/api/tasks/{id}` | обновить | 200 |
| DELETE | `/api/tasks/{id}` | удалить | 204 |

Тело для создания и обновления:

```json
{"title": "Подготовить отчёт", "description": "необязательно", "status": "TODO", "dueDate": "2026-12-31"}
```

Название обязательно (до 200 символов), описание до 2000. Статус — `TODO`, `IN_PROGRESS` или `DONE`
(по умолчанию `TODO`). Срок необязателен.

Параметры списка `GET /api/tasks`:

| Параметр | Значение |
|---|---|
| `status` | `TODO`, `IN_PROGRESS`, `DONE` |
| `dueFrom`, `dueTo` | границы срока, даты вида `2026-12-31`, включительно |
| `page` | номер страницы, с 0 (по умолчанию 0) |
| `size` | размер страницы, 1–100 (по умолчанию 20) |
| `sortBy` | `CREATED_AT` (по умолчанию), `DUE_DATE`, `TITLE`, `STATUS` |
| `direction` | `ASC` или `DESC` (по умолчанию `DESC`) |

Ответ: `{"content": [...], "page": 0, "size": 20, "totalElements": 3, "totalPages": 1}`.

### Ошибки

Формат RFC 9457 (Problem Details): `400` — неверный запрос (при ошибках в полях есть объект `errors`),
`401` — нет или неверный токен, `404` — задача не найдена (в том числе чужая), `409` — email уже занят.

### Пример

Укажите свой email: пользователь с одним адресом регистрируется один раз (повторная регистрация вернёт 409).

```
URL=https://javarush-task-manager.onrender.com

TOKEN=$(curl -s -X POST $URL/api/auth/register -H 'Content-Type: application/json' \
  -d '{"name":"Анна","email":"user@example.com","password":"password123"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')

curl -X POST $URL/api/tasks -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Проверить API","dueDate":"2026-12-31"}'

curl "$URL/api/tasks?status=TODO&sortBy=DUE_DATE&direction=ASC" -H "Authorization: Bearer $TOKEN"
```

### Мониторинг

`GET /actuator/health` открыт всем (только статус; подробности видны с токеном). `GET /actuator/info` и
`GET /actuator/metrics` требуют токен.

## Настройка

Профили: `dev` (по умолчанию) и `prod` (в Docker и в облаке).

| Переменная | Назначение |
|---|---|
| `DATABASE_URL` | адрес БД: `jdbc:postgresql://хост/база?sslmode=require` |
| `DATABASE_USERNAME`, `DATABASE_PASSWORD` | учётные данные БД |
| `JWT_SECRET` | секрет подписи токенов, не короче 32 символов (сгенерировать: `openssl rand -base64 32`) |
| `PORT` | порт приложения (по умолчанию 8080) |

В профиле `dev` переменные не нужны: используется база H2 в памяти, а секрет JWT создаётся случайным при каждом
запуске (после перезапуска ранее выданные токены перестают действовать). В профиле `prod` без `JWT_SECRET`
приложение не запустится. Секреты в репозитории не хранятся.

## Запуск

Нужен JDK 25.

```
./gradlew bootRun     # локально, профиль dev, http://localhost:8080
./gradlew build       # сборка и тесты
```

Через Docker (приложение и PostgreSQL, профиль prod). Сначала создайте файл с настройками по образцу:

```
cp .env.example .env     # укажите DB_PASSWORD и JWT_SECRET
docker compose up --build
```

Только образ приложения:

```
docker build -t taskmanager .
docker run -p 8080:8080 -e DATABASE_URL=jdbc:postgresql://host/db -e DATABASE_USERNAME=... \
  -e DATABASE_PASSWORD=... -e JWT_SECRET=<не короче 32 символов> taskmanager
```

## Тесты

`./gradlew build` запускает 23 теста: репозиторий задач, REST-API задач (создание, фильтры, изоляция
пользователей, ошибки), регистрация и вход, доступ к Actuator, логирование запросов, правила для секрета JWT, запуск приложения.

## CI/CD и деплой

Пайплайн GitHub Actions (`.github/workflows/ci-cd.yml`):

1. сборка и тесты — на каждый pull request и push в `develop` и `deploy`;
2. сборка Docker-образа (проверка);
3. деплой в Render — при push в ветку `deploy`, по Deploy Hook (адрес хранится в секрете репозитория).

Ветки: `develop` — рабочая, `deploy` — то, что выложено в облако, `main` — итоговая версия.
