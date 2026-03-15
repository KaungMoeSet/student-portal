package org.manulife.studentportal.dto.marks;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MarkActionResponse {
    private String message;
    private Long examId;
    private Long studentId;
    private int affectedCount;
    private int createdCount;
    private int updatedCount;
    private int deletedCount;
    private int skippedCount;
}
