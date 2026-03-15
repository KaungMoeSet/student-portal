package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.exam.ExamCycleResponse;
import org.manulife.studentportal.entity.ExamCycle;
import org.manulife.studentportal.entity.ExamSubject;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExamCycleMapper {
    public ExamCycleResponse toResponse(ExamCycle examCycle) {
        return ExamCycleResponse.builder()
                .id(examCycle.getId())
                .name(examCycle.getName())
                .classroomId(examCycle.getClassroom().getId())
                .classroomName(examCycle.getClassroom().getName())
                .build();
    }

    public ExamCycleResponse toDetailResponse(ExamCycle examCycle, List<ExamSubject> examSubjects) {
        return ExamCycleResponse.builder()
                .id(examCycle.getId())
                .name(examCycle.getName())
                .classroomId(examCycle.getClassroom().getId())
                .classroomName(examCycle.getClassroom().getName())
                .examSubjects(examSubjects == null ? List.of() : examSubjects.stream()
                        .map(es -> ExamCycleResponse.ExamSubjectDetail.builder()
                                .id(es.getId())
                                .examSubject(es.getClassSubject().getSubject().getName())
                                .startTime(es.getStartTime())
                                .endTime(es.getEndTime())
                                .maxMarks(es.getMaxMarks())
                                .build())
                        .toList())
                .build();
    }
}
