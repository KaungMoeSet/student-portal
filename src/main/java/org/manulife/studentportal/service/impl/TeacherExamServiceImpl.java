package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.exam.ExamCycleRequest;
import org.manulife.studentportal.dto.exam.ExamCycleResponse;
import org.manulife.studentportal.dto.exam.ExamSubjectRequest;
import org.manulife.studentportal.dto.exam.ExamSubjectResponse;
import org.manulife.studentportal.entity.*;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.ExamCycleMapper;
import org.manulife.studentportal.mapper.ExamSubjectMapper;
import org.manulife.studentportal.repository.*;
import org.manulife.studentportal.service.TeacherExamService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TeacherExamServiceImpl implements TeacherExamService {

    private final ExamCycleRepository examCycleRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final ClassroomRepository classroomRepository;
    private final MarkRepository markRepository;
    private final TeacherAccessHelper teacherAccessHelper;
    private final ExamCycleMapper examCycleMapper;
    private final ExamSubjectMapper examSubjectMapper;

    @Override
    @Transactional
    public ExamCycleResponse createExamCycle(ExamCycleRequest request) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();
        teacherAccessHelper.assertAssignedToClassroom(
                teacher.getId(),
                request.classroomId(),
                "Cannot create exam cycle for a classroom you are not assigned to."
        );

        Classroom classroom = classroomRepository.findById(request.classroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        // Create exam cycle for the teacher-owned classroom
        ExamCycle examCycle = new ExamCycle();
        examCycle.setName(request.name());
        examCycle.setClassroom(classroom);

        try {
            examCycle = examCycleRepository.save(examCycle);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessConflictException("Exam cycle with this name already exists for the classroom.");
        }

        return examCycleMapper.toResponse(examCycle);
    }

    @Override
    @Transactional
    public ExamCycleResponse updateExamCycle(Long cycleId, ExamCycleRequest request) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();

        ExamCycle examCycle = examCycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));

        teacherAccessHelper.assertAssignedToClassroom(
                teacher.getId(),
                examCycle.getClassroom().getId(),
                "Cannot update exam cycle for a classroom you are not assigned to."
        );

        boolean classroomChanged = !examCycle.getClassroom().getId().equals(request.classroomId());
        if (classroomChanged) {
            if (examSubjectRepository.existsByExamCycleId(cycleId)) {
                throw new BusinessConflictException("Cannot change classroom while exam subjects exist in this cycle.");
            }

            teacherAccessHelper.assertAssignedToClassroom(
                    teacher.getId(),
                    request.classroomId(),
                    "Cannot move exam cycle to a classroom you are not assigned to."
            );
        }

        Classroom classroom = classroomRepository.findById(request.classroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        examCycle.setName(request.name());
        examCycle.setClassroom(classroom);

        try {
            examCycle = examCycleRepository.save(examCycle);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessConflictException("Exam cycle with this name already exists for the classroom.");
        }

        return examCycleMapper.toResponse(examCycle);
    }

    @Override
    @Transactional
    public void deleteExamCycle(Long cycleId) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();

        ExamCycle examCycle = examCycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));

        teacherAccessHelper.assertAssignedToClassroom(
                teacher.getId(),
                examCycle.getClassroom().getId(),
                "Cannot delete exam cycle for a classroom you are not assigned to."
        );

        if (examSubjectRepository.existsByExamCycleId(cycleId)) {
            throw new BusinessConflictException("Cannot delete exam cycle while exam subjects exist.");
        }

        examCycleRepository.delete(examCycle);
    }

    @Override
    @Transactional
    public ExamSubjectResponse createExamSubject(ExamSubjectRequest request) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();

        ExamCycle examCycle = examCycleRepository.findById(request.examCycleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));

        ClassSubject classSubject = classSubjectRepository.findById(request.classSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Class-subject not found"));

        teacherAccessHelper.assertOwnsClassSubject(
                teacher.getId(),
                classSubject,
                "Cannot schedule exam for a class/subject you don't teach."
        );

        if (!classSubject.getClassroom().getId().equals(examCycle.getClassroom().getId())) {
            throw new BusinessConflictException("Exam cycle classroom must match class-subject classroom.");
        }

        ExamSubject examSubject = new ExamSubject();
        examSubject.setExamCycle(examCycle);
        examSubject.setClassSubject(classSubject);
        examSubject.setStartTime(request.startTime());
        examSubject.setEndTime(request.endTime());
        examSubject.setMaxMarks(request.maxMarks());

        try {
            examSubject = examSubjectRepository.save(examSubject);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessConflictException("Exam already exists for this class/subject in this cycle.");
        }

        return examSubjectMapper.toResponse(examSubject);
    }

    @Override
    @Transactional
    public void removeExamSubject(Long examSubjectId) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();
        ExamSubject examSubject = teacherAccessHelper.requireOwnedExam(
                teacher.getId(),
                examSubjectId,
                "Cannot remove exam subject you don't own.",
                "Exam subject not found"
        );

        if (markRepository.existsByExamSubjectId(examSubjectId)) {
            throw new BusinessConflictException("Cannot remove exam subject while marks already exist.");
        }

        examSubjectRepository.delete(examSubject);
    }
}
