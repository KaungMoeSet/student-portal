package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.ExamSubject;
import org.manulife.studentportal.repository.projection.ExamScheduleView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamSubjectRepository extends JpaRepository<ExamSubject, Long> {
    boolean existsByClassSubjectId(Long classSubjectId);

    boolean existsByExamCycleIdAndClassSubjectId(Long examCycleId, Long classSubjectId);

    boolean existsByExamCycleId(Long examCycleId);

    List<ExamSubject> findByExamCycleId(Long examCycleId);

    List<ExamSubject> findByClassSubjectTeacherId(Long teacherId);

    @Query(value = "select * from v_exam_schedule where teacher_id = :teacherId", nativeQuery = true)
    List<ExamScheduleView> findScheduleByTeacherId(Long teacherId);

    @Query(value = "select * from v_exam_schedule where teacher_id = :teacherId and classroom_id = :classroomId", nativeQuery = true)
    List<ExamScheduleView> findScheduleByTeacherIdAndClassroomId(@Param("teacherId") Long teacherId,
                                                                 @Param("classroomId") Long classroomId);
}
