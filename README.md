# Task & Workflow Management REST API

A backend REST API built with **Java, Spring Boot, Spring Data JPA, and MySQL** that manages tasks with strict workflow state-transition validation, filtering, and centralized exception handling.

## Tech Stack
- **Backend:** Java, Spring Boot, Spring Web (REST), Spring Data JPA, Jakarta Validation
- **Database:** MySQL
- **Build Tool:** Maven

## Key Features
- Full CRUD operations for tasks (`/api/tasks`)
- Dynamic filtering by `status`, `priority`, and `assignee`
- **Workflow State Machine:** Enforces valid status transitions (`TODO` → `IN_PROGRESS` / `BLOCKED`, `IN_PROGRESS` → `DONE` / `BLOCKED` / `TODO`, etc.) and blocks invalid jumps (e.g., `TODO` → `DONE`)
- Global exception handling (`@RestControllerAdvice`) with structured JSON error responses (`400`, `404`)
- Automatic `createdAt` and `updatedAt` timestamp auditing

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/tasks` | Create a new task |
| `GET` | `/api/tasks` | Get all tasks (optional query params: `status`, `priority`, `assignee`) |
| `GET` | `/api/tasks/{id}` | Get task by ID |
| `PUT` | `/api/tasks/{id}` | Update task details |
| `PATCH` | `/api/tasks/{id}/status` | Update task workflow status (validated) |
| `DELETE` | `/api/tasks/{id}` | Delete a task |

## Setup & Run
1. Create a MySQL database named `task_workflow_db`.
2. Update MySQL port, username, and password in `src/main/resources/application.properties`.
3. Run `TaskWorkflowApiApplication.java` or execute `mvn spring-boot:run`.