package org.manulife.studentportal.dto.marks;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarksRequest {
    @NotNull
    private Long studentId;
    @NotNull
    private Long examId;
    @NotNull
    private Double marksObtained;
}
