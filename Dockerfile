# Use a lightweight JRE image for running the application
FROM eclipse-temurin:21-jre

# Set the working directory
WORKDIR /app

# The JAR file is expected to be in the build/libs directory (from CI artifacts)
COPY build/libs/*.jar app.jar

# Expose the application port
EXPOSE 8081

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
