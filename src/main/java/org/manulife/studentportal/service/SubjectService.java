package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.subject.SubjectRequest;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SubjectService {

    Page<SubjectResponse> getAllSubjects(Pageable pageable);

    SubjectResponse getSubjectById(Long subjectId);

    SubjectResponse createSubject(SubjectRequest request);

    SubjectResponse updateSubject(Long subjectId, SubjectRequest request);

    void deleteSubject(Long subjectId);
}
