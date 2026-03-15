package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.exam.ExamSubjectResponse;
import org.manulife.studentportal.entity.ExamSubject;
import org.springframework.stereotype.Component;

@Component
public class ExamSubjectMapper {

    public ExamSubjectResponse toResponse(ExamSubject examSubject) {
        return ExamSubjectResponse.builder()
                .id(examSubject.getId())
                .examCycleId(examSubject.getExamCycle().getId())
                .classSubjectId(examSubject.getClassSubject().getId())
                .startTime(examSubject.getStartTime())
                .endTime(examSubject.getEndTime())
                .maxMarks(examSubject.getMaxMarks())
                .build();
    }
}
