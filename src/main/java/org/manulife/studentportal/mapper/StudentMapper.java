package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.dto.student.StudentAdminDetailResponse;
import org.manulife.studentportal.dto.student.StudentExamResult;
import org.manulife.studentportal.dto.student.StudentResponse;
import org.manulife.studentportal.dto.student.StudentSubjectInfo;
import org.manulife.studentportal.entity.Classroom;
import org.manulife.studentportal.entity.Student;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.manulife.studentportal.repository.projection.StudentMarkView;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StudentMapper {

    public StudentResponse toResponse(Student student, String message) {
        String classroomName = student.getClassroom() == null ? null : student.getClassroom().getName();
        return StudentResponse.builder()
                .id(student.getId())
                .message(message)
                .username(student.getUser().getUsername())
                .classroom(classroomName)
                .build();
    }

    public StudentResponse toResponse(Student student) {
        String classroomName = student.getClassroom() == null ? null : student.getClassroom().getName();
        return StudentResponse.builder()
                .id(student.getId())
                .username(student.getUser().getUsername())
                .classroom(classroomName)
                .build();
    }

    public StudentResponse toStudentResponse(Student student) {
        return StudentResponse.builder()
                .id(student.getId())
                .username(student.getUser().getUsername())
                .build();
    }

    private ClassroomResponse toStudentDetailResponse(Classroom classroom) {
        if (classroom == null) return null;
        return ClassroomResponse.builder()
                .id(classroom.getId())
                .name(classroom.getName())
                .build();
    }

    public List<StudentResponse> toResponseList(List<Student> students) {
        return students.stream()
                .map(this::toResponse)
                .toList();
    }

    public Page<StudentResponse> toResponsePage(Page<Student> studentPage) {
        return studentPage.map(this::toResponse);
    }

    public StudentAdminDetailResponse toAdminDetailResponse(Student student,
                                                            List<ClassroomAssignmentView> assignments,
                                                            List<StudentMarkView> marks,
                                                            Long createdBy,
                                                            Long updatedBy) {
        return StudentAdminDetailResponse.builder()
                .id(student.getId())
                .username(student.getUser().getUsername())
                .classroom(toStudentDetailResponse(student.getClassroom()))
                .subjects(assignments == null ? null : assignments.stream()
                        .map(a -> StudentSubjectInfo.builder()
                                .subject(a.getSubjectName())
                                .subjectCode(a.getSubjectCode())
                                .teacher(a.getTeacherUsername())
                                .build())
                        .toList())
                .examResults(marks == null ? null : marks.stream()
                        .map(m -> StudentExamResult.builder()
                                .examCycle(m.getExamCycleName())
                                .subject(m.getSubjectName())
                                .score(m.getMarksObtained())
                                .maxMarks(m.getMaxMarks())
                                .build())
                        .toList())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .createdBy(createdBy)
                .updatedBy(updatedBy)
                .build();
    }
}
