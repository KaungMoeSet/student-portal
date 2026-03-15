package org.manulife.studentportal.dto.exam;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExamCycleResponse {
    private Long id;
    private String name;
    private Long classroomId;
    private String classroomName;
    private List<ExamSubjectDetail> examSubjects;

    @Getter
    @Builder
    public static class ExamSubjectDetail {
        private Long id;
        private String examSubject;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer maxMarks;
    }
}
