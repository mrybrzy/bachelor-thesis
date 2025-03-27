FROM openjdk:23-jdk-slim AS build

RUN apt-get update && \
    apt-get install -y --no-install-recommends wget unzip && \
    wget https://services.gradle.org/distributions/gradle-8.12.1-bin.zip -P /tmp && \
    unzip /tmp/gradle-8.12.1-bin.zip -d /opt && \
    rm /tmp/gradle-8.12.1-bin.zip && \
    ln -s /opt/gradle-8.12.1/bin/gradle /usr/local/bin/gradle

WORKDIR /app

COPY gradlew /app/gradlew
COPY gradle /app/gradle
COPY build.gradle /app/build.gradle
COPY settings.gradle /app/settings.gradle

COPY . /app/

RUN ./gradlew clean checkstyleMain test build --no-daemon

RUN ls -l /app

RUN ./gradlew bootJar --no-daemon -x test

EXPOSE 8080

FROM openjdk:23-jdk-slim

WORKDIR /app

COPY --from=build /app/build/libs/*.jar /app/app.jar

ENV SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/postgres
ENV SPRING_DATASOURCE_USERNAME=postgres
ENV SPRING_DATASOURCE_PASSWORD=docker
ENV SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver
ENV SPRING_JPA_HIBERNATE_DDL_AUTO=update
ENV SPRING_LIQUIBASE_ENABLED=true

CMD ["java", "-jar", "/app/app.jar"]
