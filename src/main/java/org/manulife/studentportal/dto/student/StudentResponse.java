package org.manulife.studentportal.dto.student;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentResponse {
    private Long id;
    private String message;
    private String username;
    private String classroom;
    private List<StudentSubjectInfo> subjects;
    private List<StudentExamResult> examResults;
}
