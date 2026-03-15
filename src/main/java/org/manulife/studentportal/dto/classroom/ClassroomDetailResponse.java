package org.manulife.studentportal.dto.classroom;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ClassroomDetailResponse {

    private Long id;
    private String name;

    private List<ClassTeacherAssignment> teachers;

    private List<StudentSummary> students;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassTeacherAssignment {
        private Long id;
        private String teacher;
        private String subject;
        private String subjectCode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentSummary {
        private Long id;
        private String username;
    }
}
