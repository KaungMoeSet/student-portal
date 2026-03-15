package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.exam.ExamCycleRequest;
import org.manulife.studentportal.dto.exam.ExamCycleResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExamCycleService {

    ExamCycleResponse create(ExamCycleRequest request);

    ExamCycleResponse update(Long id, ExamCycleRequest request);

    ExamCycleResponse getExamCycleDetail(Long id);

    Page<ExamCycleResponse> getAll(Pageable pageable);

    void delete(Long id);
}
