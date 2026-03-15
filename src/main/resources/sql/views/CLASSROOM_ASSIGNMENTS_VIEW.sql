CREATE OR REPLACE VIEW v_classroom_assignments AS
SELECT
    cs.id                AS class_subject_id,
    cs.classroom_id      AS classroom_id,
    c.name               AS classroom_name,
    cs.subject_id        AS subject_id,
    s.name               AS subject_name,
    s.code               AS subject_code,
    cs.teacher_id        AS teacher_id,
    u.username           AS teacher_username,
    u.id                 AS user_id,
    cs.created_at,
    cs.updated_at
FROM class_subjects cs
         JOIN classrooms c    ON c.id = cs.classroom_id AND c.deleted = 0
         JOIN subjects s      ON s.id = cs.subject_id    AND s.deleted = 0
         JOIN teachers t      ON t.id = cs.teacher_id    AND t.deleted = 0
         JOIN users u         ON u.id = t.user_id        AND u.deleted = 0
WHERE cs.deleted = 0;