package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.ExamCycle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamCycleRepository extends JpaRepository<ExamCycle, Long> {

    @EntityGraph(attributePaths = {"classroom"})
    @Query("select ec from ExamCycle ec")
    Page<ExamCycle> findAllForAdmin(Pageable pageable);

    boolean existsByClassroomId(Long classroomId);

    boolean existsByNameAndClassroomId(String name, Long classroomId);

    boolean existsByNameAndClassroomIdAndIdNot(String name, Long classroomId, Long id);
}
