package org.manulife.studentportal.dto.student;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ExamWithMarksDto {
    private Long examSubjectId;
    private Long examId;
    private String examName;
    private LocalDateTime examDate;
    private String subjectName;
    private String subjectCode;
    private Double maxMarks;
    private Double marksObtained;
    private String grade;
}
