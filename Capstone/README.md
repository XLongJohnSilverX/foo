# Project Tracker Capstone

This is a project tracking application built with Spring Boot, JPA, Spring Security, and Thymeleaf.

## Features

- **Secure Authentication**: User signup and login with password hashing and Spring Security.
- **Project/WorkItem CRUD**: CRUD operations for projects and work items.
- **Unified Search**: Real-time filtering of items, projects, and users.
- **Responsive GUI**: Built with Bootstrap 5 for easy clean frontend design.

## Prerequisites

- **Java 17** or higher
- **PostgreSQL**
- **Gradle**

## Getting Started

### 1. Database Setup
The application is configured to connect to a PostgreSQL database:
- **URL**: `jdbc:postgresql://localhost:5433/postgres`

You can inject the URL, USERNAME, and PASSWORD by setting environment variables:
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

## DO NOT COMMIT YOUR DATABASE SECRETS TO THE REPO!!!

### 2. Build the Project
Use the Gradle wrapper to build the application:
```bash
./gradlew build
```

### 3. Run the Application
Start the Spring Boot application:
```bash
./gradlew bootRun
```
The app will be available at `http://localhost:8080`.

### 4. Running Tests
To run the unit tests:
```bash
./gradlew test
```

## Project Structure

- `src/main/java`: Backend logic.
- `src/main/resources/templates`: Thymeleaf HTML templates.
- `src/main/resources/static`: Static assets.
- `src/test/java`: Unit and integration tests.

## Notes

- **Adding new WorkItem types**: Extend the `WorkItem` class and add a new `@DiscriminatorValue`.
- **Security**: All routes except `/login` and `/signup` require authentication.
- **Database**: Hibernate is set to `update` mode, so it will automatically create/update tables on startup.
