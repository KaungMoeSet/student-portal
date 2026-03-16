# Student Portal

Spring Boot backend for a role-based school portal with admin, teacher, and student workflows.

## Design Logic (High-Level)

- Keep domain rules in service classes, not controllers.
- Use focused DTOs per API use case to avoid exposing entities directly.
- Favor explicit authorization checks in both Spring Security and service-layer ownership checks.
- Keep reads efficient through projection views for assignment and result use cases.

## Entity Relationship Decisions

```mermaid
erDiagram
    USER ||--|| TEACHER : "owns"
    USER ||--|| STUDENT : "owns"
    CLASSROOM ||--o{ STUDENT : "has"
    CLASSROOM ||--o{ CLASS_SUBJECT : "offers"
    SUBJECT ||--o{ CLASS_SUBJECT : "mapped"
    TEACHER ||--o{ CLASS_SUBJECT : "teaches"
    CLASSROOM ||--o{ EXAM_CYCLE : "exam cycles"
    EXAM_CYCLE ||--o{ EXAM_SUBJECT : "scheduled"
    CLASS_SUBJECT ||--o{ EXAM_SUBJECT : "assessed"
    STUDENT ||--o{ MARK : "scores"
    EXAM_SUBJECT ||--o{ MARK : "marks"
```

- All entities inherit `BaseEntity` for audit fields, optimistic lock `version`, and soft delete (`deleted`).
- `ClassSubject` is a deliberate junction entity to model: classroom + subject + teacher assignment.
- `ExamSubject` attaches scheduling and max marks to a specific `ExamCycle` + `ClassSubject` pair.
- `Mark` references `Student` and `ExamSubject` so score ownership and exam ownership remain traceable.

## Security Approach

- JWT-based stateless authentication.
- Endpoint security via role annotations (`@IsAdmin`, `@IsTeacher`, `@IsStudent`).
- Method-level/ownership validations in services (for example, teacher can only modify their own exam resources).
- Centralized exception mapping in `GlobalExceptionHandler` for consistent API error responses.

## API and Service Structure

- `controller` layer: transport and request validation only.
- `service` layer: business logic, access checks, lifecycle constraints.
- `repository` layer: JPA repositories + projection views for dashboard/result read models.
- `mapper` layer: conversion between entities/projections and API DTOs.

### Main API groups

- `/api/auth/*` - login/logout/password flows.
- `/api/admin/*` - administration of classrooms, users, subjects, teachers, students, exams.
- `/api/teacher/me/*` - teacher dashboard, classes, exams, marks management.
- `/api/student/me/*` - student exams, grades, overall grade, and overview.

## Refactor Notes (March 2026)

### Admin domain

- Standardized delete/remove responses to `204 No Content` across admin controllers.
- Added explicit `BusinessConflictException` usage for admin business-rule conflicts.
- Improved list/detail read performance with targeted `@EntityGraph` admin queries.
- Improved auth hardening for password reset completion and JWT configuration fail-fast checks.
- Cleaned naming consistency in classroom/admin service contracts.

### Teacher domain

- Standardized exam create/delete responses (`201` for create, `204` for delete).
- Extracted shared teacher auth/ownership checks into `TeacherAccessHelper`.
- Reduced query hotspots in teacher dashboard mark/exam flows with batched repository queries.
- Aligned teacher naming from `classId` to `classroomId` in controller/service symbols.
- Added mark value validation to reject negative, fractional, and above-max scores.

## How to Run

### Option A: Docker Compose (app + MySQL + Redis)

```bat
docker compose up --build
```

App default URL:

- `http://localhost:8080`

### Option B: Run app locally (DB/Redis provided separately)

Set environment variables required by `application_config.yaml` / `application_secret.yaml`:

- `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DB`, `MYSQL_USER`, `MYSQL_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`
- `JWT_SECRET`, `JWT_EXPIRATION`

Then run:

```bat
mvnw.cmd spring-boot:run
```

## Seed Data

Application startup includes a data initializer for demo entities (admin, classrooms, subjects, teachers, students, exam-related samples).
ViewInitializer.java is also included to populate the database with sample data.

