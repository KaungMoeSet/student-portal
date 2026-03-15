package org.manulife.studentportal.dto.classroom;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import org.manulife.studentportal.dto.student.StudentResponse;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClassroomResponse {
    private Long id;
    private String name;
    private List<StudentResponse> students;
}
