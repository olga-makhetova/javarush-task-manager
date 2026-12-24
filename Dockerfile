# Этап 1: сборка исполняемого jar (JDK + Gradle wrapper из проекта)
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# Сначала только файлы сборки: слой с зависимостями кешируется, пока они не менялись
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies > /dev/null

COPY src src
RUN ./gradlew --no-daemon bootJar -x test

# Этап 2: лёгкий образ только с JRE; приложение запускается не от root
FROM eclipse-temurin:25-jre
RUN useradd --system --create-home app
WORKDIR /app
COPY --from=build /workspace/build/libs/app.jar app.jar
USER app

# Профиль prod: подключение к БД и секрет JWT берутся из переменных окружения
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080

# Ограничение памяти по лимиту контейнера (на бесплатных хостингах его обычно 512 МБ)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
