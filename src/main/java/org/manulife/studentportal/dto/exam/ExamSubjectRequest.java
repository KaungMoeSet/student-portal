package org.manulife.studentportal.dto.exam;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ExamSubjectRequest(
        @NotNull(message = "Exam cycle id is required") Long examCycleId,
        @NotNull(message = "Class-subject id is required") Long classSubjectId,
        @NotNull(message = "Start time is required") LocalDateTime startTime,
        @NotNull(message = "End time is required") LocalDateTime endTime,
        @NotNull(message = "Max marks is required") @Min(1) Integer maxMarks
) {}
