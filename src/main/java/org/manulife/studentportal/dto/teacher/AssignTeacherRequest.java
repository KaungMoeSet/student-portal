package org.manulife.studentportal.dto.teacher;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignTeacherRequest {
    @NotNull(message = "Classroom id is required")
    private Long classroomId;

    @NotNull(message = "Subject id is required")
    private Long subjectId;

    @NotNull(message = "Teacher id is required")
    private Long teacherId;
}
