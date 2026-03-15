package org.manulife.studentportal.dto.teacher;

import lombok.Builder;
import lombok.Getter;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.dto.exam.ExamResponse;
import org.manulife.studentportal.dto.subject.SubjectResponse;

import java.util.List;
import java.util.Set;

@Getter
@Builder
public class TeacherOverviewResponse {
    private Long teacherId;
    private String username;
    private Summary summary;
    private List<Assignment> assignments;
    private Set<ClassroomResponse> classes;
    private Set<SubjectResponse> subjects;
    private List<ExamResponse> upcomingExams;

    @Getter
    @Builder
    public static class Summary {
        private int assignmentCount;
        private int classCount;
        private int subjectCount;
        private int studentCount;
        private int upcomingExamCount;
    }
}
