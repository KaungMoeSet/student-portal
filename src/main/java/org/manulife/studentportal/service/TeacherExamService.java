package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.exam.ExamCycleRequest;
import org.manulife.studentportal.dto.exam.ExamCycleResponse;
import org.manulife.studentportal.dto.exam.ExamSubjectRequest;
import org.manulife.studentportal.dto.exam.ExamSubjectResponse;

public interface TeacherExamService {

    ExamCycleResponse createExamCycle(ExamCycleRequest request);

    ExamCycleResponse updateExamCycle(Long cycleId, ExamCycleRequest request);

    void deleteExamCycle(Long cycleId);

    ExamSubjectResponse createExamSubject(ExamSubjectRequest request);

    void removeExamSubject(Long examSubjectId);
}
