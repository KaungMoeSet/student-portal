CREATE OR REPLACE VIEW v_exam_schedule AS
SELECT
    es.id                AS exam_subject_id,
    es.exam_cycle_id     AS exam_cycle_id,
    ec.name              AS exam_cycle_name,
    es.class_subject_id  AS class_subject_id,
    cs.classroom_id      AS classroom_id,
    c.name               AS classroom_name,
    cs.subject_id        AS subject_id,
    subj.name            AS subject_name,
    subj.code            AS subject_code,
    cs.teacher_id        AS teacher_id,
    u.username           AS teacher_username,
    es.start_time        AS start_time,
    es.end_time          AS end_time,
    es.max_marks         AS max_marks,
    es.created_at        AS created_at,
    es.updated_at        AS updated_at
FROM exam_subjects es
         JOIN exam_cycles ec
              ON ec.id = es.exam_cycle_id
                  AND ec.deleted = 0
         JOIN class_subjects cs
              ON cs.id = es.class_subject_id
                  AND cs.deleted = 0
         JOIN classrooms c
              ON c.id = cs.classroom_id
                  AND c.deleted = 0
         JOIN subjects subj
              ON subj.id = cs.subject_id
                  AND subj.deleted = 0
         JOIN teachers t
              ON t.id = cs.teacher_id
                  AND t.deleted = 0
         JOIN users u
              ON u.id = t.user_id
                  AND u.deleted = 0
WHERE es.deleted = 0

UNION ALL

SELECT
    NULL                 AS exam_subject_id,
    ec.id                AS exam_cycle_id,
    ec.name              AS exam_cycle_name,
    NULL                 AS class_subject_id,
    ec.classroom_id      AS classroom_id,
    c.name               AS classroom_name,
    NULL                 AS subject_id,
    NULL                 AS subject_name,
    NULL                 AS subject_code,
    cs.teacher_id        AS teacher_id,
    u.username           AS teacher_username,
    NULL                 AS start_time,
    NULL                 AS end_time,
    NULL                 AS max_marks,
    ec.created_at        AS created_at,
    ec.updated_at        AS updated_at
FROM exam_cycles ec
         JOIN classrooms c
              ON c.id = ec.classroom_id
                  AND c.deleted = 0
         JOIN class_subjects cs
              ON cs.classroom_id = ec.classroom_id
                  AND cs.deleted = 0
         JOIN teachers t
              ON t.id = cs.teacher_id
                  AND t.deleted = 0
         JOIN users u
              ON u.id = t.user_id
                  AND u.deleted = 0
WHERE ec.deleted = 0
  AND NOT EXISTS (
    SELECT 1
    FROM exam_subjects es2
             JOIN class_subjects cs2
                  ON cs2.id = es2.class_subject_id
                      AND cs2.deleted = 0
    WHERE es2.deleted = 0
      AND es2.exam_cycle_id = ec.id
      AND cs2.teacher_id = cs.teacher_id
);