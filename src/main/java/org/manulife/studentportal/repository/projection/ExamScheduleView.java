package org.manulife.studentportal.repository.projection;

import java.time.LocalDateTime;

public interface ExamScheduleView {
    Long getExamSubjectId();
    Long getExamCycleId();
    String getExamCycleName();
    Long getClassSubjectId();
    Long getClassroomId();
    String getClassroomName();
    Long getSubjectId();
    String getSubjectName();
    String getSubjectCode();
    Long getTeacherId();
    String getTeacherUsername();
    LocalDateTime getStartTime();
    LocalDateTime getEndTime();
    Integer getMaxMarks();
}
