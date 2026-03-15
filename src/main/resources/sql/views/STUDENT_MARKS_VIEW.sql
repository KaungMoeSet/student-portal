CREATE OR REPLACE VIEW v_student_marks AS
SELECT
    m.id                 AS mark_id,
    m.student_id,
    stu.user_id          AS student_user_id,
    stu_user.username    AS student_username,
    stu.classroom_id     AS classroom_id,
    c.name               AS classroom_name,
    m.exam_subject_id,
    es.exam_cycle_id,
    ec.name              AS exam_cycle_name,
    es.start_time,
    es.end_time,
    es.max_marks,
    m.score              AS marks_obtained,
    cs.subject_id,
    subj.name            AS subject_name,
    subj.code            AS subject_code,
    cs.teacher_id,
    t_user.username      AS teacher_username,
    m.created_at,
    m.updated_at
FROM marks m
         JOIN exam_subjects es      ON es.id = m.exam_subject_id   AND es.deleted = 0
         JOIN exam_cycles ec        ON ec.id = es.exam_cycle_id    AND ec.deleted = 0
         JOIN class_subjects cs     ON cs.id = es.class_subject_id AND cs.deleted = 0
         JOIN classrooms c          ON c.id = cs.classroom_id      AND c.deleted = 0
         JOIN subjects subj         ON subj.id = cs.subject_id     AND subj.deleted = 0
         JOIN teachers t            ON t.id = cs.teacher_id        AND t.deleted = 0
         JOIN users t_user          ON t_user.id = t.user_id       AND t_user.deleted = 0
         JOIN students stu          ON stu.id = m.student_id       AND stu.deleted = 0
         JOIN users stu_user        ON stu_user.id = stu.user_id   AND stu_user.deleted = 0
WHERE m.deleted = 0;