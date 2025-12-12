# Stage 1: Build the application
FROM gradle:8.5.0-jdk21 AS builder
WORKDIR /app
COPY . .
RUN ./gradlew build -x test --no-daemon

# Stage 2: Run the application
FROM openjdk:21-slim
WORKDIR /app
COPY --from=builder /app/app/build/libs/app-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
