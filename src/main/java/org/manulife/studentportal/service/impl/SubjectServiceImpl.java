package org.manulife.studentportal.service.impl;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.subject.SubjectRequest;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.entity.Subject;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.SubjectMapper;
import org.manulife.studentportal.repository.ClassSubjectRepository;
import org.manulife.studentportal.repository.SubjectRepository;
import org.manulife.studentportal.service.SubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;
    private final ClassSubjectRepository classSubjectRepository;

    @Override
    public Page<SubjectResponse> getAllSubjects(Pageable pageable) {
        return subjectRepository.findAll(pageable)
                .map(subjectMapper::toResponse);
    }

    @Override
    public SubjectResponse getSubjectById(Long subjectId) {
        Subject student = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        return subjectMapper.toResponse(student);
    }

    @Override
    public SubjectResponse createSubject(SubjectRequest request) {
        validateUniqueCode(request.getCode());

        Subject subject = new Subject();
        subject.setName(request.getName());
        subject.setCode(request.getCode());

        return subjectMapper.toResponse(subjectRepository.save(subject));
    }

    @Override
    public SubjectResponse updateSubject(Long subjectId, SubjectRequest request) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        boolean inUse = classSubjectRepository.existsBySubjectId(subjectId);

        if (inUse) {
            throw new ValidationException("Subject code cannot be changed after it is assigned to a class");
        }

        if (!subject.getCode().equals(request.getCode())) {
            validateUniqueCode(request.getCode());
        }

        subject.setName(request.getName());
        subject.setCode(request.getCode());

        return subjectMapper.toResponse(subjectRepository.save(subject));
    }

    @Override
    @Transactional
    public void deleteSubject(Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        if (classSubjectRepository.existsBySubjectId(subjectId)) {
            throw new ValidationException("Subject is assigned to a class and cannot be deleted");
        }

        subjectRepository.delete(subject);

    }

    private void validateUniqueCode(String code) {
        subjectRepository.findByCode(code)
                .ifPresent(u -> {
                    throw new ValidationException("Subject code already exists");
                });
    }
}
