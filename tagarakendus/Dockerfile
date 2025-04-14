# Use OpenJDK 21 as base image for the build stage
FROM openjdk:21-jdk-slim AS build

# Install dependencies (Gradle)
RUN apt-get update && \
    apt-get install -y --no-install-recommends wget unzip && \
    wget https://services.gradle.org/distributions/gradle-8.5-bin.zip -P /tmp && \
    unzip /tmp/gradle-8.5-bin.zip -d /opt && \
    rm /tmp/gradle-8.5-bin.zip && \
    ln -s /opt/gradle-8.5/bin/gradle /usr/local/bin/gradle

# Set working directory for build
WORKDIR /app

# Copy Gradle-related files (to optimize caching)
COPY gradlew /app/gradlew
COPY gradle /app/gradle
COPY build.gradle /app/build.gradle
COPY settings.gradle /app/settings.gradle

# Ensure gradlew is executable
RUN chmod +x /app/gradlew

# Pre-download dependencies (helps with caching)
RUN ./gradlew dependencies --no-daemon

# Copy the rest of the source code
COPY . /app/

# Build the application
RUN ./gradlew bootJar --no-daemon -x test

# Create the final runtime image
FROM openjdk:21-jdk-slim

WORKDIR /app

# Copy the built JAR from the build stage
COPY --from=build /app/build/libs/*.jar /app/app.jar

# Load environment variables from .env file
# Set environment variables for Spring Boot (from .env file at runtime)
ENV SPRING_DATASOURCE_URL=${SPRING_DATASOURCE_URL}
ENV SPRING_DATASOURCE_USERNAME=${SPRING_DATASOURCE_USERNAME}
ENV SPRING_DATASOURCE_PASSWORD=${SPRING_DATASOURCE_PASSWORD}
ENV SPRING_DATASOURCE_DRIVER_CLASS_NAME=${SPRING_DATASOURCE_DRIVER_CLASS_NAME}
ENV SPRING_JPA_HIBERNATE_DDL_AUTO=${SPRING_JPA_HIBERNATE_DDL_AUTO}
ENV SPRING_LIQUIBASE_ENABLED=${SPRING_LIQUIBASE_ENABLED}

# Expose the application port (default for Spring Boot)
EXPOSE 8080

# Run the Spring Boot application
CMD ["java", "-jar", "/app/app.jar"]
