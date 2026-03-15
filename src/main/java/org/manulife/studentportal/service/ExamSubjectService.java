package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.exam.ExamSubjectRequest;
import org.manulife.studentportal.dto.exam.ExamSubjectResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExamSubjectService {

    ExamSubjectResponse create(ExamSubjectRequest request);

    ExamSubjectResponse update(Long id, ExamSubjectRequest request);

    ExamSubjectResponse getById(Long id);

    Page<ExamSubjectResponse> getAll(Pageable pageable);

    void delete(Long id);
}
