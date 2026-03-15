package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.ClassSubject;
import org.manulife.studentportal.entity.Classroom;
import org.manulife.studentportal.entity.Subject;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ClassSubjectRepository extends JpaRepository<ClassSubject, Long> {

    boolean existsBySubjectId(Long subjectId);

    boolean existsByTeacherIdAndClassroomId(Long teacherId, Long classroomId);

    boolean existsByClassroomId(Long classroomId);

    ClassSubject findByClassroomIdAndSubjectId(Long classroomId, Long subjectId);

    @Query("select distinct cs.classroom from ClassSubject cs where cs.teacher.id = :teacherId")
    Set<Classroom> findDistinctClassroomsByTeacherId(@Param("teacherId") Long teacherId);

    @Query("select distinct cs.classroom.id from ClassSubject cs where cs.teacher.id = :teacherId")
    Set<Long> findDistinctClassroomIdsByTeacherId(@Param("teacherId") Long teacherId);

    @Query("select distinct cs.subject from ClassSubject cs where cs.teacher.id = :teacherId")
    Set<Subject> findDistinctSubjectsByTeacherId(@Param("teacherId") Long teacherId);

    boolean existsByTeacherId(Long teacherId);

    Optional<ClassSubject> findFirstByClassroomIdAndSubjectId(Long classroomId, Long subjectId);

    @Query(value = "select * from v_classroom_assignments", nativeQuery = true)
    List<ClassroomAssignmentView> findAllAssignments();

    @Query(value = "select * from v_classroom_assignments where teacher_id = :teacherId", nativeQuery = true)
    List<ClassroomAssignmentView> findAssignmentsByTeacherId(@Param("teacherId") Long teacherId);

    @Query(value = "select * from v_classroom_assignments where classroom_id = :classroomId", nativeQuery = true)
    List<ClassroomAssignmentView> findAssignmentsByClassroomId(@Param("classroomId") Long classroomId);
}
