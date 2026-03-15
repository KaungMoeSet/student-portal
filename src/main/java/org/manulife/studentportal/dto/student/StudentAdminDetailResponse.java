package org.manulife.studentportal.dto.student;

import lombok.Builder;
import lombok.Data;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class StudentAdminDetailResponse {

    private Long id;
    private String username;
    private ClassroomResponse classroom;
    private List<StudentSubjectInfo> subjects;
    private List<StudentExamResult> examResults;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
}
