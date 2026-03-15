package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.student.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    Page<StudentResponse> getAllStudents(Pageable pageable);

    StudentAdminDetailResponse getStudentById(Long studentId);

    StudentResponse createStudent(CreateStudentRequest request);

    StudentResponse updateStudent(Long studentId, UpdateStudentRequest request);

    void deleteStudent(Long studentId);

    StudentResponse assignClassroom(Long studentId, Long classroomId);

    void removeClassroom(Long studentId);
}
