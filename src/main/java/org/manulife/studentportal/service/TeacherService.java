package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.teacher.CreateTeacherResponse;
import org.manulife.studentportal.dto.teacher.TeacherRequest;
import org.manulife.studentportal.dto.teacher.TeacherResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TeacherService {

    Page<TeacherResponse> getAllTeachers(Pageable pageable);

    TeacherResponse getTeacherDetail(Long teacherId);

    CreateTeacherResponse createTeacher(TeacherRequest request);

    TeacherResponse updateTeacher(Long teacherId, TeacherRequest request);

    void deleteTeacher(Long teacherId);
}
