package org.manulife.studentportal.repository;

import org.manulife.studentportal.entity.ClassRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<ClassRoom, Long> {
}
