package org.manulife.studentportal.dto.marks;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarkRequest {
    @NotNull
    private Long studentId;
    @NotNull
    private Double marksObtained;
}
