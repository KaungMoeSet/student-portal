package org.manulife.studentportal.dto.student;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StudentOverviewResponse {
    private Long studentId;
    private String username;
    private ClassroomInfo classroom;
    private List<SubjectTeacherInfo> subjects;

    @Data
    @Builder
    public static class ClassroomInfo {
        private Long id;
        private String name;
    }

    @Data
    @Builder
    public static class SubjectTeacherInfo {
        private String subject;
        private String subjectCode;
        private String teacher;
    }
}
