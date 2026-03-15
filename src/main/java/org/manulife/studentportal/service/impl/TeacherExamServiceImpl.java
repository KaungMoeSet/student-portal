package org.manulife.studentportal.service.impl;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.exam.ExamCycleRequest;
import org.manulife.studentportal.dto.exam.ExamCycleResponse;
import org.manulife.studentportal.dto.exam.ExamSubjectRequest;
import org.manulife.studentportal.dto.exam.ExamSubjectResponse;
import org.manulife.studentportal.entity.*;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.ExamCycleMapper;
import org.manulife.studentportal.mapper.ExamSubjectMapper;
import org.manulife.studentportal.repository.*;
import org.manulife.studentportal.security.CustomUserDetails;
import org.manulife.studentportal.service.TeacherExamService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherExamServiceImpl implements TeacherExamService {

    private final ExamCycleRepository examCycleRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final ClassroomRepository classroomRepository;
    private final MarkRepository markRepository;
    private final TeacherRepository teacherRepository;
    private final ExamCycleMapper examCycleMapper;
    private final ExamSubjectMapper examSubjectMapper;

    @Override
    public ExamCycleResponse createExamCycle(ExamCycleRequest request) {
        Teacher teacher = getCurrentLoginTeacher();

        // Ensure teacher is assigned to the classroom via any class-subject
        if (!classSubjectRepository.existsByTeacherIdAndClassroomId(teacher.getId(), request.classroomId())) {
            throw new AccessDeniedException("Cannot create exam cycle for a classroom you are not assigned to.");
        }

        Classroom classroom = classroomRepository.findById(request.classroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        // 4️⃣ Create exam cycle
        ExamCycle examCycle = new ExamCycle();
        examCycle.setName(request.name());
        examCycle.setClassroom(classroom);

        try {
            examCycle = examCycleRepository.save(examCycle);
        } catch (DataIntegrityViolationException ex) {
            throw new ValidationException("Exam cycle with this name already exists for the classroom.");
        }

        return examCycleMapper.toResponse(examCycle);
    }

    @Override
    public ExamCycleResponse updateExamCycle(Long cycleId, ExamCycleRequest request) {
        Teacher teacher = getCurrentLoginTeacher();

        ExamCycle examCycle = examCycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));

        if (!classSubjectRepository.existsByTeacherIdAndClassroomId(teacher.getId(), examCycle.getClassroom().getId())) {
            throw new AccessDeniedException("Cannot update exam cycle for a classroom you are not assigned to.");
        }

        boolean classroomChanged = !examCycle.getClassroom().getId().equals(request.classroomId());
        if (classroomChanged) {
            if (examSubjectRepository.existsByExamCycleId(cycleId)) {
                throw new ValidationException("Cannot change classroom while exam subjects exist in this cycle.");
            }

            if (!classSubjectRepository.existsByTeacherIdAndClassroomId(teacher.getId(), request.classroomId())) {
                throw new AccessDeniedException("Cannot move exam cycle to a classroom you are not assigned to.");
            }
        }

        Classroom classroom = classroomRepository.findById(request.classroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        examCycle.setName(request.name());
        examCycle.setClassroom(classroom);

        try {
            examCycle = examCycleRepository.save(examCycle);
        } catch (DataIntegrityViolationException ex) {
            throw new ValidationException("Exam cycle with this name already exists for the classroom.");
        }

        return examCycleMapper.toResponse(examCycle);
    }

    @Override
    public void deleteExamCycle(Long cycleId) {
        Teacher teacher = getCurrentLoginTeacher();

        ExamCycle examCycle = examCycleRepository.findById(cycleId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));

        if (!classSubjectRepository.existsByTeacherIdAndClassroomId(teacher.getId(), examCycle.getClassroom().getId())) {
            throw new AccessDeniedException("Cannot delete exam cycle for a classroom you are not assigned to.");
        }

        if (examSubjectRepository.existsByExamCycleId(cycleId)) {
            throw new ValidationException("Cannot delete exam cycle while exam subjects exist.");
        }

        examCycleRepository.delete(examCycle);
    }

    @Override
    public ExamSubjectResponse createExamSubject(ExamSubjectRequest request) {
        Teacher teacher = getCurrentLoginTeacher();

        ExamCycle examCycle = examCycleRepository.findById(request.examCycleId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam cycle not found"));

        ClassSubject classSubject = classSubjectRepository.findById(request.classSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Class-subject not found"));

        // Ownership checks
        if (!classSubject.getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("Cannot schedule exam for a class/subject you don't teach.");
        }

        if (!classSubject.getClassroom().getId().equals(examCycle.getClassroom().getId())) {
            throw new ValidationException("Exam cycle classroom must match class-subject classroom.");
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
            throw new ValidationException("Exam already exists for this class/subject in this cycle.");
        }

        return examSubjectMapper.toResponse(examSubject);
    }

    @Override
    public void removeExamSubject(Long examSubjectId) {
        Teacher teacher = getCurrentLoginTeacher();

        ExamSubject examSubject = examSubjectRepository.findById(examSubjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam subject not found"));

        if (!examSubject.getClassSubject().getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("Cannot remove exam subject you don't own.");
        }

        if (markRepository.existsByExamSubjectId(examSubjectId)) {
            throw new ValidationException("Cannot remove exam subject while marks already exist.");
        }

        examSubjectRepository.delete(examSubject);
    }

    private Teacher getCurrentLoginTeacher() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails user)) {
            throw new AccessDeniedException("Unauthenticated");
        }

        return teacherRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }
}
