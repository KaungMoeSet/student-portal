package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    @EntityGraph(attributePaths = {"user", "classroom"})
    @Query("select s from Student s")
    Page<Student> findAllForAdmin(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "classroom"})
    @Query("select s from Student s where s.id = :studentId")
    Optional<Student> findAdminDetailById(Long studentId);

    List<Student> findByClassroomIdIn(Collection<Long> classroomIds);

    Page<Student> findByClassroomId(Long classroomId, Pageable pageable);

    Optional<Student> findByUserId(Long userId);
}
