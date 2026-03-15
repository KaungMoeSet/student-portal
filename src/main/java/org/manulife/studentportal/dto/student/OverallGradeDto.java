package org.manulife.studentportal.dto.student;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OverallGradeDto {
    private Double overallPercentage;
    private String grade;
}
