# --- BUILD STAGE ---
FROM eclipse-temurin:21-jdk AS builder

# Set working directory
WORKDIR /app

# Copy necessary files for dependency resolution
COPY . .

# Build the application
RUN chmod +x ./gradlew && ./gradlew clean bootJar --no-daemon -x test

# --- RUN STAGE ---
FROM eclipse-temurin:21-jre

# Set work directory
WORKDIR /app

# Copy built jar
COPY --from=builder /app/build/libs/*.jar app.jar

# Expose the default Spring Boot port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
