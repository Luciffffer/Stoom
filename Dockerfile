# syntax=docker/dockerfile:1.5
# --- BUILD STAGE ---
FROM eclipse-temurin:21-jdk AS builder

# Set working directory
WORKDIR /app

# Copy necessary files for dependency resolution
COPY build.gradle.kts settings.gradle.kts gradlew ./
COPY gradle gradle

# Resolve dependencies
RUN --mount=type=secret,id=gitlab_maven_read_token \
    export GITLAB_MAVEN_READ_TOKEN=$(cat /run/secrets/gitlab_maven_read_token) && \
    chmod +x ./gradlew && \
    ./gradlew dependencies --no-daemon \

# Copy the rest of the source code
COPY src src

# Build the application
RUN --mount=type=secret,id=gitlab_maven_read_token \
    export GITLAB_MAVEN_READ_TOKEN=$(cat /run/secrets/gitlab_maven_read_token) && \
    ./gradlew clean bootJar --no-daemon -x test \

# --- RUN STAGE ---
FROM eclipse-temurin:21-jre

# Set work directory
WORKDIR /app

# Copy built jar
COPY --from=builder /app/build/libs/*.jar app.jar

# Expose port 8081
EXPOSE 8081

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
