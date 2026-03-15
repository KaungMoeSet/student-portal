package org.manulife.studentportal.dto.exam;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ExamCycleRequest(
        @NotBlank(message = "Name is required") String name,
        @NotNull(message = "Classroom id is required") Long classroomId
) {}
