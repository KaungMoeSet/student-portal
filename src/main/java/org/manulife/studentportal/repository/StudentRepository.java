package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByClassroomIdIn(Collection<Long> classroomIds);

    Page<Student> findByClassroomId(Long classroomId, Pageable pageable);

    java.util.Optional<Student> findByUserId(Long userId);
}
