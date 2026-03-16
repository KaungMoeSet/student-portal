package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.Classroom;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    @EntityGraph(attributePaths = {"students", "students.user"})
    @Query("select c from Classroom c where c.id = :classroomId")
    Optional<Classroom> findAdminDetailById(Long classroomId);

    Optional<Classroom> findByName(String name);
}
