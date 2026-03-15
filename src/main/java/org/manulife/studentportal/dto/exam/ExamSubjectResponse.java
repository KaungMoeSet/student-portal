package org.manulife.studentportal.dto.exam;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ExamSubjectResponse {
    private Long id;
    private Long examCycleId;
    private Long classSubjectId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxMarks;
}
