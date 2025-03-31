# Use OpenJDK 21 instead of unreleased 23
FROM openjdk:21-jdk-slim AS build

# Install dependencies
RUN apt-get update && \
    apt-get install -y --no-install-recommends wget unzip && \
    wget https://services.gradle.org/distributions/gradle-8.5-bin.zip -P /tmp && \
    unzip /tmp/gradle-8.5-bin.zip -d /opt && \
    rm /tmp/gradle-8.5-bin.zip && \
    ln -s /opt/gradle-8.5/bin/gradle /usr/local/bin/gradle

# Set working directory
WORKDIR /app

# Copy Gradle-related files first (caching optimization)
COPY gradlew /app/gradlew
COPY gradle /app/gradle
COPY build.gradle /app/build.gradle
COPY settings.gradle /app/settings.gradle

# Ensure gradlew is executable
RUN chmod +x /app/gradlew

# Pre-download dependencies (helps with caching)
RUN ./gradlew dependencies --no-daemon

# Copy the source code
COPY . /app/

# Build the application
RUN ./gradlew bootJar --no-daemon -x test

# Create the final runtime image
FROM openjdk:21-jdk-slim

WORKDIR /app

# Copy the built JAR from the build stage
COPY --from=build /app/build/libs/*.jar /app/app.jar

# Set environment variables for Spring Boot
ENV SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/postgres
ENV SPRING_DATASOURCE_USERNAME=postgres
ENV SPRING_DATASOURCE_PASSWORD=docker
ENV SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver
ENV SPRING_JPA_HIBERNATE_DDL_AUTO=update
ENV SPRING_LIQUIBASE_ENABLED=true

# Expose the application port
EXPOSE 8080

# Run the application
CMD ["java", "-jar", "/app/app.jar"]
