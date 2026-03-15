package org.manulife.studentportal.mapper;

import org.manulife.studentportal.dto.exam.ExamResponse;
import org.manulife.studentportal.repository.projection.ExamScheduleView;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExamMapper {

    public List<ExamResponse> toResponseList(List<ExamScheduleView> exams) {
        if (exams == null || exams.isEmpty()) return  List.of();
        return exams.stream()
                .map(e -> ExamResponse.builder()
                        .examId(e.getExamCycleId())
                        .examName(e.getExamCycleName())
                        .classId(e.getClassroomId())
                        .classroomName(e.getClassroomName())
                        .examSubjectId(e.getExamSubjectId())
                        .subjectName(e.getSubjectName())
                        .startTime(e.getStartTime())
                        .endTime(e.getEndTime())
                        .maxMarks(e.getMaxMarks())
                        .build())
                .toList();
    }
}
