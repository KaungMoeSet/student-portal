package org.manulife.studentportal.dto.teacher;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Getter
public class ClassSubjectResponse {
    private Long id;
    private String teacher;
    private String classroom;
    private String subject;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


