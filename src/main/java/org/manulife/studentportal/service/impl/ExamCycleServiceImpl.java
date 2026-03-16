package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.exam.ExamCycleRequest;
import org.manulife.studentportal.dto.exam.ExamCycleResponse;
import org.manulife.studentportal.entity.Classroom;
import org.manulife.studentportal.entity.ExamCycle;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.ExamCycleMapper;
import org.manulife.studentportal.repository.ClassroomRepository;
import org.manulife.studentportal.repository.ExamCycleRepository;
import org.manulife.studentportal.repository.ExamSubjectRepository;
import org.manulife.studentportal.service.ExamCycleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExamCycleServiceImpl implements ExamCycleService {

    private final ExamCycleRepository examCycleRepository;
    private final ClassroomRepository classroomRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final ExamCycleMapper examCycleMapper;

    @Override
    @Transactional
    public ExamCycleResponse create(ExamCycleRequest request) {
        validateExamCycleNameAvailable(request.name(), request.classroomId());

        ExamCycle examCycle = new ExamCycle();
        apply(examCycle, request);
        return examCycleMapper.toResponse(examCycleRepository.save(examCycle));
    }

    @Override
    @Transactional
    public ExamCycleResponse update(Long id, ExamCycleRequest request) {
        ExamCycle examCycle = findExamCycle(id);

        // Prevent changing classroom when exam subjects already exist
        if (!examCycle.getClassroom().getId().equals(request.classroomId())
                && examSubjectRepository.existsByExamCycleId(examCycle.getId())) {
            throw new BusinessConflictException("Cannot move exam cycle to a different classroom while exam subjects exist.");
        }

        validateExamCycleNameAvailable(request.name(), request.classroomId(), examCycle.getId());

        apply(examCycle, request);
        return examCycleMapper.toResponse(examCycleRepository.save(examCycle));
    }

    @Override
    @Transactional(readOnly = true)
    public ExamCycleResponse getExamCycleDetail(Long id) {
        ExamCycle examCycle = findExamCycle(id);
        var examSubjects = examSubjectRepository.findByExamCycleId(examCycle.getId());
        return examCycleMapper.toDetailResponse(examCycle, examSubjects);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExamCycleResponse> getAll(Pageable pageable) {
        return examCycleRepository.findAllForAdmin(pageable)
                .map(examCycleMapper::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ExamCycle examCycle = findExamCycle(id);

        if (examSubjectRepository.existsByExamCycleId(examCycle.getId())) {
            throw new BusinessConflictException("Cannot delete exam cycle while exam subjects exist.");
        }

        examCycleRepository.delete(examCycle);
    }

    private void apply(ExamCycle examCycle, ExamCycleRequest request) {
        Classroom classroom = classroomRepository.findById(request.classroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
        examCycle.setName(request.name());
        examCycle.setClassroom(classroom);
    }

    private ExamCycle findExamCycle(Long id) {
        return examCycleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));
    }

    private void validateExamCycleNameAvailable(String name, Long classroomId) {
        if (examCycleRepository.existsByNameAndClassroomId(name, classroomId)) {
            throw new BusinessConflictException("Exam cycle name already exists for this classroom.");
        }
    }

    private void validateExamCycleNameAvailable(String name, Long classroomId, Long examCycleId) {
        if (examCycleRepository.existsByNameAndClassroomIdAndIdNot(name, classroomId, examCycleId)) {
            throw new BusinessConflictException("Exam cycle name already exists for this classroom.");
        }
    }
}
