package org.manulife.studentportal.repository.projection;

import java.time.LocalDateTime;

public interface StudentMarkView {
    Long getMarkId();
    Long getStudentId();
    Long getStudentUserId();
    String getStudentUsername();
    Long getClassroomId();
    String getClassroomName();
    Long getExamSubjectId();
    Long getExamCycleId();
    String getExamCycleName();
    LocalDateTime getStartTime();
    LocalDateTime getEndTime();
    Integer getMaxMarks();
    Integer getMarksObtained();
    Long getSubjectId();
    String getSubjectName();
    String getSubjectCode();
    Long getTeacherId();
    String getTeacherUsername();
}
