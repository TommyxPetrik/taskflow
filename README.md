# TaskFlow

[![TaskFlow CI](https://github.com/TommyxPetrik/taskflow/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/TommyxPetrik/taskflow/actions/workflows/ci.yml)

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.1-green)
![React](https://img.shields.io/badge/React-Frontend-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)

## Overview

TaskFlow is a full-stack project and task management application
designed to help teams organize projects, collaborate on tasks,
track progress and manage deadlines.

The project demonstrates practical software engineering skills,
including backend development, REST API design, authentication,
authorization, relational database design, asynchronous processing,
automated testing and containerization.

## Features

### Authentication and Security

- User registration and login
- JWT-based authentication
- BCrypt password hashing
- Role-based access control
- Project membership validation
- Protected REST API endpoints

### Project Management

- Create, update and delete projects
- Search and paginate projects
- Manage project members
- Assign project-specific roles
- Track project deadlines

### Task Management

- Create, update and delete tasks
- Assign tasks to project members
- Task priorities and types
- Task workflow validation
- Optimistic locking
- Task comments
- Task activity history

### Notifications

- Real-time notifications using WebSocket and STOMP
- Asynchronous assignment notifications
- Scheduled deadline reminders
- Unread notification counter

### Dashboard

- Project statistics
- Task status distribution
- Task priority distribution
- Overdue task statistics
- Project completion progress

## Screenshots

### Dashboard

![Dashboard](docs/screenshots/dashboard.png)

### Projects

![Projects](docs/screenshots/projects.png)

### Task Board

![Task Board](docs/screenshots/tasks.png)

### Task Details

![Task Details](docs/screenshots/task-detail.png)

### API Documentation

![Swagger UI](docs/screenshots/swagger.png)

## Technology Stack

| Layer                   | Technologies                            |
| ----------------------- | --------------------------------------- |
| Backend                 | Java 17, Spring Boot, Maven             |
| Security                | Spring Security, JWT, BCrypt            |
| Database                | PostgreSQL, Spring Data JPA, Hibernate  |
| Migrations              | Flyway                                  |
| Frontend                | JavaScript, React, Vite, Bootstrap      |
| API communication       | Axios, REST API                         |
| Real-time communication | WebSocket, STOMP                        |
| Testing                 | JUnit, Mockito, MockMvc, Testcontainers |
| Documentation           | Swagger, OpenAPI                        |
| DevOps                  | Docker, Docker Compose, Nginx           |
| CI                      | GitHub Actions                          |

## System Architecture

```mermaid
flowchart TD
    U[Web Browser] --> N[Nginx Reverse Proxy]

    N --> R[React Frontend]
    N -->|REST API| C[Spring Boot Controllers]
    N -->|WebSocket| W[WebSocket Broker]

    C --> S[Spring Security and JWT]
    S --> B[Business Logic - Services]
    B --> P[JPA Repositories]
    P --> D[(PostgreSQL)]

    B --> E[Application Events]
    E --> A[Async Notification Worker]
    A --> D
    A --> W

    T[Scheduled Deadline Reminders] --> B
```

## Backend Architecture

The backend follows a layered architecture:

- Controller: handles HTTP requests and responses.
- Service: implements business logic.
- Repository: manages database access.
- Entity: represents persistent database objects.
- DTO: defines API request and response structures.
- Mapper: converts entities into DTOs.
- Security: handles authentication and authorization.
- Exception: handles application errors.
- Configuration: defines application infrastructure.

## Design Principles and Patterns

- Dependency Injection
- Separation of Concerns
- Repository Pattern
- Strategy Pattern
- DTO Pattern
- Event-Driven Architecture
- Asynchronous Processing
- Layered Architecture
- Transaction Management
- Optimistic Locking

## Project Roles

| Role      | Description                                    |
| --------- | ---------------------------------------------- |
| OWNER     | Full project management permissions            |
| MANAGER   | Project and task management                    |
| DEVELOPER | Task collaboration and task management         |
| VIEWER    | Read-only project access, subject to API rules |

## Getting Started

### Prerequisites

- Git
- Docker Engine or Docker Desktop
- Docker Compose

Java, Maven, Node.js and PostgreSQL are not required
on the host machine when using Docker Compose.

### 1. Clone the repository

```bash
git clone https://github.com/TommyxPetrik/taskflow.git
cd taskflow
```

### 2. Configure environment variables

Create a `.env` file in the project root using `.env.example`
as a template.

The following variables are required:

| Variable    | Description                           |
| ----------- | ------------------------------------- |
| DB_PASSWORD | PostgreSQL database password          |
| JWT_SECRET  | Base64-encoded random JWT signing key |

Use a unique database password and a securely generated JWT key.
Do not commit the `.env` file.

For Windows PowerShell, generate the configuration with:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()

$jwtBytes = New-Object byte[] 64
$dbBytes = New-Object byte[] 24

$rng.GetBytes($jwtBytes)
$rng.GetBytes($dbBytes)
$rng.Dispose()

$jwtSecret = [Convert]::ToBase64String($jwtBytes)
$dbPassword = [BitConverter]::ToString($dbBytes).Replace("-", "").ToLower()

@(
    "DB_PASSWORD=$dbPassword"
    "JWT_SECRET=$jwtSecret"
) | Set-Content -Encoding ascii .env
```

Only run this script when setting up a new environment.
Do not overwrite existing database credentials unintentionally.

### 3. Start the application

```bash
docker compose up --build -d
```

### 4. Open the application

| Service      | URL                                   |
| ------------ | ------------------------------------- |
| Frontend     | http://localhost:5173                 |
| Swagger UI   | http://localhost:5173/swagger-ui.html |
| OpenAPI      | http://localhost:5173/v3/api-docs     |
| Health check | http://localhost:5173/api/health      |

Register a new user account after starting the application.

Database tables are initialized automatically using
Flyway migrations.

### Stop the application

```bash
docker compose down
```

Database data is preserved using a Docker volume.

## API Documentation

Interactive API documentation is available through Swagger UI.

Main API endpoints include:

| Method | Endpoint                 | Description              |
| ------ | ------------------------ | ------------------------ |
| POST   | /api/auth/register       | Register a user          |
| POST   | /api/auth/login          | Authenticate a user      |
| GET    | /api/projects            | Get accessible projects  |
| POST   | /api/projects            | Create a project         |
| GET    | /api/projects/{id}       | Get project details      |
| PUT    | /api/projects/{id}       | Update a project         |
| DELETE | /api/projects/{id}       | Delete a project         |
| GET    | /api/projects/{id}/tasks | Get project tasks        |
| POST   | /api/projects/{id}/tasks | Create a task            |
| GET    | /api/notifications       | Get notifications        |
| GET    | /api/dashboard           | Get dashboard statistics |

Protected endpoints require a valid Bearer JWT token.

## Testing

The backend includes unit and integration tests covering
business logic, permissions, authentication, project management
and application initialization.

### Run backend tests

Docker must be running for Testcontainers integration tests.

Windows:

```powershell
cd backend
.\mvnw.cmd clean verify
```

Linux or macOS:

```bash
cd backend
bash ./mvnw clean verify
```

Integration tests use a separate PostgreSQL container.
They do not require access to the development database.

### Check the frontend

```bash
cd frontend
npm ci
npm run lint --if-present
npm run build
```

## Continuous Integration

GitHub Actions automatically runs the CI workflow
for pushes and pull requests targeting the main
and develop branches.

The pipeline includes:

1. Java compilation and backend tests.
2. Frontend linting and production build.
3. Docker image builds.
4. Docker Compose integration smoke tests.
5. Application health and API availability checks.

## Project Structure

```text
taskflow/
├── .github/
│   └── workflows/
├── backend/
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── src/test/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── src/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── compose.yaml
├── .env.example
├── .gitignore
└── README.md
```

## Future Improvements

- Refresh token authentication
- Drag-and-drop Kanban board enhancements
- File attachments
- Email notifications
- Advanced reporting
- Production deployment and monitoring

## Author

**Tomas Petrik**

Java and Full-Stack Developer Portfolio Project

GitHub: https://github.com/TommyxPetrik
