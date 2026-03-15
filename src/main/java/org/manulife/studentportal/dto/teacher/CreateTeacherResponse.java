package org.manulife.studentportal.dto.teacher;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateTeacherResponse {
    private Long id;
    private String username;
    private List<Assignment> assignments;
    private String generatedPassword;
    private String message;
}
