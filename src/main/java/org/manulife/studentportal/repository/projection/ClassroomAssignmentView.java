package org.manulife.studentportal.repository.projection;

public interface ClassroomAssignmentView {
    Long getClassSubjectId();
    Long getClassroomId();
    String getClassroomName();
    Long getSubjectId();
    String getSubjectName();
    String getSubjectCode();
    Long getTeacherId();
    String getTeacherUsername();
}
