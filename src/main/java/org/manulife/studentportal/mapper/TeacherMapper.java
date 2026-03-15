package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.dto.exam.ExamResponse;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.dto.teacher.Assignment;
import org.manulife.studentportal.dto.teacher.CreateTeacherResponse;
import org.manulife.studentportal.dto.teacher.TeacherOverviewResponse;
import org.manulife.studentportal.dto.teacher.TeacherResponse;
import org.manulife.studentportal.entity.Teacher;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Component
public class TeacherMapper {

    public TeacherResponse toResponse(Teacher teacher) {
        return TeacherResponse.builder()
                .id(teacher.getId())
                .username(teacher.getUser().getUsername())
                .createdAt(teacher.getCreatedAt())
                .updatedAt(teacher.getUpdatedAt())
                .build();
    }

    public CreateTeacherResponse toCreateResponse(Teacher teacher) {
        return CreateTeacherResponse.builder()
                .id(teacher.getId())
                .username(teacher.getUser().getUsername())
                .message("Teacher created successfully.")
                .build();
    }

    public TeacherResponse toUpdateResponse(Teacher teacher) {
        return TeacherResponse.builder()
                .id(teacher.getId())
                .username(teacher.getUser().getUsername())
                .updatedAt(teacher.getUpdatedAt())
                .build();
    }

    public TeacherResponse toResponseWithAssignments(List<ClassroomAssignmentView> views) {
        if (views == null || views.isEmpty()) {
            // fallback, maybe teacher exists but has no assignments
            return TeacherResponse.builder()
                    .assignments(Collections.emptyList())
                    .build();
        }

        ClassroomAssignmentView first = views.get(0);

        List<Assignment> assignments = toAssignments(views);

        return TeacherResponse.builder()
                .id(first.getTeacherId())
                .username(first.getTeacherUsername())
                .assignments(assignments)
                .build();
    }

    public TeacherOverviewResponse toOverviewResponse(Teacher  teacher,
                                                      List<ClassroomAssignmentView> assignments,
                                                      Set<ClassroomResponse> classes,
                                                      Set<SubjectResponse> subjects,
                                                      int studentCount,
                                                      List<ExamResponse> upcomingExams) {
        return TeacherOverviewResponse.builder()
                .teacherId(teacher.getId())
                .username(teacher.getUser().getUsername())
                .summary(TeacherOverviewResponse.Summary.builder()
                        .assignmentCount(assignments.size())
                        .classCount(classes.size())
                        .subjectCount(subjects.size())
                        .studentCount(studentCount)
                        .upcomingExamCount(upcomingExams.size())
                        .build())
                .assignments(this.toAssignments(assignments))
                .classes(classes)
                .subjects(subjects)
                .upcomingExams(upcomingExams)
                .build();
    }

    public List<Assignment> toAssignments(List<ClassroomAssignmentView> views) {
        if (views == null || views.isEmpty()) {
            return Collections.emptyList();
        }

        return views.stream()
                .map(v -> Assignment.builder()
                        .classSubjectId(v.getClassSubjectId())
                        .classroom(v.getClassroomName())
                        .subject(v.getSubjectName())
                        .subjectCode(v.getSubjectCode())
                        .build())
                .toList();
    }
}
