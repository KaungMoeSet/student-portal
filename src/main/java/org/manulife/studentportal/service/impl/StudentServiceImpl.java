package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.GeneratedPassword;
import org.manulife.studentportal.dto.student.*;
import org.manulife.studentportal.entity.*;
import org.manulife.studentportal.enums.Role;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.StudentMapper;
import org.manulife.studentportal.repository.*;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.manulife.studentportal.repository.projection.StudentMarkView;
import org.manulife.studentportal.security.PasswordService;
import org.manulife.studentportal.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepo;
    private final UserRepository userRepo;
    private final ClassroomRepository classRepo;
    private final ClassSubjectRepository classSubjectRepo;
    private final MarkRepository markRepo;
    private final PasswordService passwordService;
    private final StudentMapper studentMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> getAllStudents(Pageable pageable) {
        return studentRepo.findAllForAdmin(pageable)
                .map(studentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentAdminDetailResponse getStudentById(Long studentId) {
        Student student = studentRepo.findAdminDetailById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        List<ClassroomAssignmentView> assignments = student.getClassroom() == null
                ? List.of()
                : classSubjectRepo.findAssignmentsByClassroomId(student.getClassroom().getId());

        List<StudentMarkView> marks = markRepo.findViewsByStudentUserId(student.getUser().getId());

        return studentMapper.toAdminDetailResponse(student,assignments,marks,student.getCreatedBy(),student.getUpdatedBy());
    }

    @Override
    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        validateUsernameAvailable(request.getUsername());
        GeneratedPassword password = passwordService.createPassword(request.getPassword());

        User user = createUser(request, password.encodedPassword());
        Student student = new Student();

        student.setUser(user);
        if (request.getClassroomId() != null) {
            Classroom classroom = classRepo.findById(request.getClassroomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
            student.setClassroom(classroom);
        }
        return studentMapper.toResponse(studentRepo.save(student));
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long studentId, UpdateStudentRequest request) {
        Student student = findStudent(studentId);

        User user = student.getUser();
        validateUsernameAvailable(request.getUsername(), user.getId());
        user.setUsername(request.getUsername());

        userRepo.save(user);
        return studentMapper.toResponse(studentRepo.save(student));
    }

    @Override
    @Transactional
    public void deleteStudent(Long studentId) {
        Student student = findStudent(studentId);

        if (markRepo.existsByStudentId(studentId)) {
            throw new BusinessConflictException("Cannot delete student with recorded marks");
        }

        if (student.getClassroom() != null) {
            throw new BusinessConflictException("Cannot delete student with assigned classroom");
        }

        User user = student.getUser();
        studentRepo.delete(student);
        userRepo.delete(user);
    }

    @Override
    @Transactional
    public StudentResponse assignClassroom(Long studentId, Long classroomId) {
        Student student = findStudent(studentId);
        Classroom classroom = classRepo.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        if (student.getClassroom() != null && student.getClassroom().getId().equals(classroomId)) {
            return studentMapper.toResponse(student);
        }

        if (markRepo.existsByStudentIdAndExamSubjectClassSubjectClassroomIdNot(studentId, classroomId)) {
            throw new BusinessConflictException("Cannot assign student to a different classroom with recorded marks");
        }

        student.setClassroom(classroom);
        return studentMapper.toResponse(studentRepo.save(student), "Student assigned to classroom successfully");
    }

    @Override
    @Transactional
    public void removeClassroom(Long studentId) {
        Student student = findStudent(studentId);

        if (student.getClassroom() == null) {
            return;
        }

        if (markRepo.existsByStudentId(studentId)) {
            throw new BusinessConflictException("Cannot remove classroom from student with recorded marks");
        }

        student.setClassroom(null);
        studentRepo.save(student);
    }

    private User createUser(CreateStudentRequest request, String encodedPassword) {
        User user = new User();

        user.setUsername(request.getUsername());
        user.setRole(Role.STUDENT);
        user.setPassword(encodedPassword);

        return userRepo.save(user);
    }

    private Student findStudent(Long studentId) {
        return studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    private void validateUsernameAvailable(String username) {
        if (userRepo.existsByUsername(username)) {
            throw new BusinessConflictException("Username already exists");
        }
    }

    private void validateUsernameAvailable(String username, Long currentUserId) {
        if (userRepo.existsByUsernameAndIdNot(username, currentUserId)) {
            throw new BusinessConflictException("Username already exists");
        }
    }
}
