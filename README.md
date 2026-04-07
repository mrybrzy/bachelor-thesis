
# SendiSemu - Web Application for Personal Budget Planning

## Description

The application is designed to be simple, user-friendly, and accessible. Its main functionalities include budgeting through expense tracking and setting savings goals. Is build using mono repo and contains Spring Boot backend based on Java 21 with PostgreSQL database and React frontend

## Remote Access

The application is available at:  [https://sendisemu.itcollege.ee](https://sendisemu.itcollege.ee)

## Installing

Clone the project using one of the following:

- **HTTPS**: [`https://github.com/mrybrzy/bachelor-thesis`](https://github.com/mrybrzy/bachelor-thesis)
- **SSH**: [`git@github.com:mrybrzy/bachelor-thesis.git`](ssh://git@github.com:mrybrzy/bachelor-thesis.git)

There is no need to build Gradle or set up the database manually.

## Running Locally

To run the application locally, ensure your Docker Desktop is running.

In the IntelliJ terminal, make sure you are in root `iaib`, enter:

```bash
docker-compose up --build -d
```

This command uses the existing Docker Compose file to build and start the database, backend, and frontend containers in the background, without displaying logs in the terminal.

Swagger documentation will be available at [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

To stop run:
```bash
docker-compose down
```

## Testing locally

Make sure the docker containers used for local running are down.

Run these commands in sequence:
```bash
cd tagarakendus && \
docker-compose up -d && \
sleep 2 && \  # Waits 2 seconds for containers to initialize
gradle test
```

## LaTex
Tex file is available in project root in `tex` directory
