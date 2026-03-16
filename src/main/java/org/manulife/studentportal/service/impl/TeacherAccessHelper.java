package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.entity.ClassSubject;
import org.manulife.studentportal.entity.ExamSubject;
import org.manulife.studentportal.entity.Teacher;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.repository.ClassSubjectRepository;
import org.manulife.studentportal.repository.ExamSubjectRepository;
import org.manulife.studentportal.repository.TeacherRepository;
import org.manulife.studentportal.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TeacherAccessHelper {

    private final TeacherRepository teacherRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final ExamSubjectRepository examSubjectRepository;

    public Teacher requireCurrentTeacher() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails user)) {
            throw new AccessDeniedException("Unauthenticated");
        }

        return teacherRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    public void assertAssignedToClassroom(Long teacherId, Long classroomId, String deniedMessage) {
        if (!classSubjectRepository.existsByTeacherIdAndClassroomId(teacherId, classroomId)) {
            throw new AccessDeniedException(deniedMessage);
        }
    }

    public void assertOwnsClassSubject(Long teacherId, ClassSubject classSubject, String deniedMessage) {
        if (!classSubject.getTeacher().getId().equals(teacherId)) {
            throw new AccessDeniedException(deniedMessage);
        }
    }

    public ExamSubject requireOwnedExam(Long teacherId, Long examId, String deniedMessage, String notFoundMessage) {
        ExamSubject exam = examSubjectRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException(notFoundMessage));

        if (!exam.getClassSubject().getTeacher().getId().equals(teacherId)) {
            throw new AccessDeniedException(deniedMessage);
        }

        return exam;
    }
}
