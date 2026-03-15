package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.ExamCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamCycleRepository extends JpaRepository<ExamCycle, Long> {

    boolean existsByClassroomId(Long classroomId);

    boolean existsByNameAndClassroomId(String name, Long classroomId);

    boolean existsByNameAndClassroomIdAndIdNot(String name, Long classroomId, Long id);
}
