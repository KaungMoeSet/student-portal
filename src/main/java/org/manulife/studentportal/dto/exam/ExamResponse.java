package org.manulife.studentportal.dto.exam;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ExamResponse {
    private Long examId;
    private String examName;
    private Long classId;
    private String classroomName;
    private Long examSubjectId;
    private String subjectName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxMarks;
}
