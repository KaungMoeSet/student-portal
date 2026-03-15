package org.manulife.studentportal.dto.student;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectGradeDto {
    private Long subjectId;
    private String subjectName;
    private String subjectCode;
    private Double averagePercentage;
    private String grade;
}
