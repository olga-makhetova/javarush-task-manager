# Task Manager

Spring Boot (Java 25, Gradle) REST API for managing personal tasks: registration/login with JWT,
task CRUD with filtering by status and due date, Actuator metrics, request logging, Docker, CI/CD.

Status: work in progress.

## Run locally

```
./gradlew bootRun        # profile "dev": in-memory H2
./gradlew build
```

Requires JDK 25.
