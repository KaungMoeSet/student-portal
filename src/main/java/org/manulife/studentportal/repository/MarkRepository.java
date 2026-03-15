package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarksRepository extends JpaRepository<Mark, Long> {

    List<Mark> findByStudentId(Long studentId);

    Optional<Mark> findByStudentIdAndExamId(Long studentId, Long examId);
}
