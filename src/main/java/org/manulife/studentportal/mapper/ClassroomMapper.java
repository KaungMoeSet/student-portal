package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.classroom.ClassroomDetailResponse;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.entity.Classroom;
import org.manulife.studentportal.entity.Student;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ClassroomMapper {

    public ClassroomResponse toResponse(Classroom classroom) {
        return ClassroomResponse.builder()
                .id(classroom.getId())
                .name(classroom.getName())
                .build();
    }


    public Set<ClassroomResponse> toClassroomResponseSet(List<ClassroomAssignmentView> assignments) {
        if (assignments == null || assignments.isEmpty()) return Set.of();

        return assignments.stream()
                .map(a -> ClassroomResponse.builder()
                        .id(a.getClassroomId())
                        .name(a.getClassroomName())
                        .build())
                .collect(Collectors.toSet());
    }

    public ClassroomDetailResponse toClassroomDetailResponse(
            Classroom classroom,
            List<ClassroomAssignmentView> assignments,
            List<Student> students
    ) {
        return ClassroomDetailResponse.builder()
                .id(classroom.getId())
                .name(classroom.getName())
                .teachers(assignments == null ? List.of() : assignments.stream()
                        .map(a -> ClassroomDetailResponse.ClassTeacherAssignment.builder()
                                .id(a.getTeacherId())
                                .teacher(a.getTeacherUsername())
                                .subject(a.getSubjectName())
                                .subjectCode(a.getSubjectCode())
                                .build())
                        .toList())
                .students(students == null ? List.of() : students.stream()
                        .map(s -> ClassroomDetailResponse.StudentSummary.builder()
                                .id(s.getId())
                                .username(s.getUser().getUsername())
                                .build())
                        .toList())
                .createdAt(classroom.getCreatedAt())
                .updatedAt(classroom.getUpdatedAt())
                .build();
    }
}
