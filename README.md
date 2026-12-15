# Project Management System

A full-stack **Java / Spring Boot 3** application built with **Maven**, **Spring Data JPA**, **Thymeleaf**, and an **H2** in-memory database for managing clients, developers, project managers, projects, and bug reports via both **REST APIs** and **MVC web views**.

## Features

- **Layered Spring Boot Architecture:** clean separation across `domain/`, `repository/`, `service/`, `controller/rest/`, and `controller/web/`.
- **Dual Interface:** full CRUD JSON REST API (`/api/*`) alongside server-rendered Thymeleaf views (`/clients`, `/developers`, `/projects`, `/project-managers`, `/project-bugs`).
- **JPA Entity Relationships & Validation:** `TABLE_PER_CLASS` inheritance (`Person` -> `Client`, `Developer`, `ProjectManager`), `@ManyToMany` developer-project assignments, `@OneToMany` bug tracking, automatic `createdAt`/`updatedAt` lifecycle hooks, and Bean Validation constraints.
- **Seeded Demo Data:** `DataInitializer` automatically populates sample clients, developers, managers, projects, and bugs on startup.
- **Automated Testing & CI:** JUnit 5 + Spring `MockMvc` integration tests executed automatically across JDK 17 and JDK 21 in [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

## Tech Stack

- **Language & Build:** Java 17+, Maven (with Maven Wrapper `mvnw`)
- **Framework:** Spring Boot 3.3 (Web, Data JPA, Thymeleaf, Validation)
- **Database:** H2 in-memory database (console enabled at `/h2-console`)
- **Testing & CI:** JUnit 5, Spring Test (`MockMvc`), GitHub Actions

## Quickstart

### Run Tests & Package

```bash
# Linux / macOS
./mvnw verify

# Windows
.\mvnw.cmd verify
```

### Run the Application Locally

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

Open:
- **Web UI:** `http://localhost:8080/`
- **H2 Console:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:project-management-system`, user: `sa`, empty password)

## REST API Endpoints

| Resource         | Endpoints                                                            |
|------------------|----------------------------------------------------------------------|
| Clients          | `GET/POST /api/clients`, `GET/PUT/DELETE /api/clients/{id}`          |
| Developers       | `GET/POST /api/developers`, `GET/PUT/DELETE /api/developers/{id}`    |
| Project Managers | `GET/POST /api/project-managers`, `GET/PUT/DELETE /api/project-managers/{id}` |
| Projects         | `GET/POST /api/projects`, `GET/PUT/DELETE /api/projects/{id}`        |
| Project Bugs     | `GET/POST /api/project-bugs`, `GET/PUT/DELETE /api/project-bugs/{id}`|

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/projectmanagement/
│   │   ├── controller/rest/    # JSON REST controllers (/api/*)
│   │   ├── controller/web/     # Thymeleaf MVC controllers
│   │   ├── domain/             # JPA entities & inheritance hierarchy
│   │   ├── initializer/        # Startup seed data (DataInitializer)
│   │   ├── repository/         # Spring Data JPA repositories
│   │   └── service/            # Business logic layer
│   └── resources/
│       ├── application.yaml
│       └── templates/          # Thymeleaf HTML views
└── test/
    └── java/com/example/projectmanagement/
        └── ProjectManagementApplicationTests.java
```
