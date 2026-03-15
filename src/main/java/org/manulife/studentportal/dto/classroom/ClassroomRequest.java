package org.manulife.studentportal.dto.classroom;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClassroomRequest {
    @NotBlank(message = "Class name is required")
    @Size(max = 100, message = "Class name must be at most 100 characters")
    private String name;
}
