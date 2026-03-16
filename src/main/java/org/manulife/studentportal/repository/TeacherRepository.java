package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    @EntityGraph(attributePaths = {"user"})
    @Query("select t from Teacher t")
    Page<Teacher> findAllForAdmin(Pageable pageable);

    @EntityGraph(attributePaths = {"user"})
    @Query("select t from Teacher t where t.id = :teacherId")
    Optional<Teacher> findAdminDetailById(Long teacherId);

    Optional<Teacher> findByUserId(Long userId);

    boolean existsTeacherByUserId(Long userId);
}
