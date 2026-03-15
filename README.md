# Student Portal ER Diagram

Entity relationships relevant to admin features:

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

Notes:
- All entities extend `BaseEntity` (id, audit fields, `deleted` soft-delete flag, optimistic `version`).
- `CLASS_SUBJECT` links a classroom, subject, and teacher (one teacher per classroom+subject enforced in service logic).
- `EXAM_SUBJECT` ties an exam cycle to a class-subject; deletion of an exam cycle is blocked when exam subjects exist.
- `MARK` ties a student to an exam subject (marks admin API pending).
