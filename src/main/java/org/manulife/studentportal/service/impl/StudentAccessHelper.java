package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.entity.Student;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.repository.StudentRepository;
import org.manulife.studentportal.security.CustomUserDetails;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StudentAccessHelper {

    private final StudentRepository studentRepository;

    public Long requireCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails user)) {
            throw new AccessDeniedException("Unauthenticated");
        }
        return user.getId();
    }

    public Student requireCurrentStudentOverview() {
        Long userId = requireCurrentUserId();
        return studentRepository.findOverviewByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    public Student requireStudentById(Long studentId) {
        return studentRepository.findAdminDetailById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }
}
