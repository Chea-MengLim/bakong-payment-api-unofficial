# Build stage: use Gradle image so we don't download Gradle each time
FROM gradle:8.7-jdk21-alpine AS build
WORKDIR /app

# Copy Gradle configuration first to cache dependencies between builds
COPY build.gradle settings.gradle* gradle ./

# Pre-resolve dependencies (cached in this layer)
RUN gradle --no-daemon dependencies || true

# Now copy source code
COPY src src

# Build the Spring Boot fat jar
RUN gradle --no-daemon bootJar -x test

# Run stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN adduser -D -s /bin/sh appuser
USER appuser

COPY --from=build /app/build/libs/*.jar app.jar

# Spring Boot listens on 8080 by default
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]