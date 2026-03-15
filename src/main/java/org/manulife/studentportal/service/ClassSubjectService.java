package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.teacher.AssignTeacherRequest;
import org.manulife.studentportal.dto.teacher.ClassSubjectResponse;

public interface ClassSubjectService {

    ClassSubjectResponse createAssignment(AssignTeacherRequest request);

    void deleteAssignment(Long classSubjId);
}
