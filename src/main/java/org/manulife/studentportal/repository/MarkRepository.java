package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.Mark;
import org.manulife.studentportal.repository.projection.StudentMarkView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface MarkRepository extends JpaRepository<Mark, Long> {
    Optional<Mark> findByStudentIdAndExamSubjectId(Long studentId, Long examSubjectId);

    boolean existsByStudentId(Long studentId);

    boolean existsByExamSubjectId(Long examSubjectId);

    boolean existsByStudentIdAndExamSubjectClassSubjectClassroomIdNot(Long studentId, Long classroomId);

    List<Mark> findByExamSubjectId(Long examSubjectId);

    List<Mark> findByExamSubjectIdAndStudentIdIn(Long examSubjectId, Collection<Long> studentIds);

    List<Mark> findByStudentId(Long studentId);

    @Query(value = "select * from v_student_marks where student_user_id = :userId", nativeQuery = true)
    List<StudentMarkView> findViewsByStudentUserId(Long userId);

    @Query(value = "select * from v_student_marks where student_user_id in (:userIds) and classroom_id = :classroomId and teacher_id = :teacherId", nativeQuery = true)
    List<StudentMarkView> findViewsByStudentUserIdsAndClassroomIdAndTeacherId(@Param("userIds") Collection<Long> userIds,
                                                                               @Param("classroomId") Long classroomId,
                                                                               @Param("teacherId") Long teacherId);
}
