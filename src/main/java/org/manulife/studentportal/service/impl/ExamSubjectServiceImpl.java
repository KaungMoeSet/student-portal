package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.exam.ExamSubjectRequest;
import org.manulife.studentportal.dto.exam.ExamSubjectResponse;
import org.manulife.studentportal.entity.ClassSubject;
import org.manulife.studentportal.entity.ExamCycle;
import org.manulife.studentportal.entity.ExamSubject;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.ExamSubjectMapper;
import org.manulife.studentportal.repository.ClassSubjectRepository;
import org.manulife.studentportal.repository.ExamCycleRepository;
import org.manulife.studentportal.repository.ExamSubjectRepository;
import org.manulife.studentportal.repository.MarkRepository;
import org.manulife.studentportal.service.ExamSubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExamSubjectServiceImpl implements ExamSubjectService {

    private final ExamSubjectRepository examSubjectRepository;
    private final ExamCycleRepository examCycleRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final MarkRepository markRepository;
    private final ExamSubjectMapper examSubjectMapper;

    @Override
    @Transactional
    public ExamSubjectResponse create(ExamSubjectRequest request) {
        validateUnique(request.examCycleId(), request.classSubjectId());
        ExamSubject examSubject = buildEntity(new ExamSubject(), request);
        return examSubjectMapper.toResponse(examSubjectRepository.save(examSubject));
    }

    @Override
    @Transactional
    public ExamSubjectResponse update(Long id, ExamSubjectRequest request) {
        ExamSubject existing = examSubjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam subject not found"));

        // Prevent moving to a different examCycle/classSubject combination if another exists
        if (!existing.getExamCycle().getId().equals(request.examCycleId()) ||
                !existing.getClassSubject().getId().equals(request.classSubjectId())) {
            validateUnique(request.examCycleId(), request.classSubjectId());
        }

        ExamSubject updated = buildEntity(existing, request);
        return examSubjectMapper.toResponse(examSubjectRepository.save(updated));
    }

    @Override
    @Transactional(readOnly = true)
    public ExamSubjectResponse getById(Long id) {
        ExamSubject examSubject = examSubjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam subject not found"));
        return examSubjectMapper.toResponse(examSubject);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExamSubjectResponse> getAll(Pageable pageable) {
        return examSubjectRepository.findAll(pageable)
                .map(examSubjectMapper::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ExamSubject examSubject = examSubjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam subject not found"));

        if (markRepository.existsByExamSubjectId(id)) {
            throw new BusinessConflictException("Cannot delete exam subject while marks exist.");
        }

        examSubjectRepository.delete(examSubject);
    }

    private ExamSubject buildEntity(ExamSubject target, ExamSubjectRequest request) {
        ExamCycle examCycle = examCycleRepository.findById(request.examCycleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));
        ClassSubject classSubject = classSubjectRepository.findById(request.classSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Class-subject not found"));

        validateScheduleWindow(request);
        validateClassroomConsistency(examCycle, classSubject);

        target.setExamCycle(examCycle);
        target.setClassSubject(classSubject);
        target.setStartTime(request.startTime());
        target.setEndTime(request.endTime());
        target.setMaxMarks(request.maxMarks());
        return target;
    }

    private void validateUnique(Long examCycleId, Long classSubjectId) {
        if (examSubjectRepository.existsByExamCycleIdAndClassSubjectId(examCycleId, classSubjectId)) {
            throw new BusinessConflictException("An exam already exists for this class/subject in the selected exam cycle.");
        }
    }

    private void validateScheduleWindow(ExamSubjectRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessConflictException("Exam end time must be after start time.");
        }
    }

    private void validateClassroomConsistency(ExamCycle examCycle, ClassSubject classSubject) {
        if (!examCycle.getClassroom().getId().equals(classSubject.getClassroom().getId())) {
            throw new BusinessConflictException("Exam cycle classroom must match class-subject classroom.");
        }
    }
}
