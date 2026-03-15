package org.manulife.studentportal.dto.teacher;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Assignment {
    private Long classSubjectId;
    private String classroom;
    private String subject;
    private String subjectCode;
}
