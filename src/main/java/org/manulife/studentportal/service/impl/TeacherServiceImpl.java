package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.GeneratedPassword;
import org.manulife.studentportal.dto.teacher.CreateTeacherResponse;
import org.manulife.studentportal.dto.teacher.TeacherRequest;
import org.manulife.studentportal.dto.teacher.TeacherResponse;
import org.manulife.studentportal.entity.Teacher;
import org.manulife.studentportal.entity.User;
import org.manulife.studentportal.enums.Role;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.TeacherMapper;
import org.manulife.studentportal.repository.ClassSubjectRepository;
import org.manulife.studentportal.repository.TeacherRepository;
import org.manulife.studentportal.repository.UserRepository;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.manulife.studentportal.security.PasswordService;
import org.manulife.studentportal.service.TeacherService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final PasswordService passwordService;
    private final TeacherMapper teacherMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<TeacherResponse> getAllTeachers(Pageable pageable) {
        return teacherRepository.findAllForAdmin(pageable)
                .map(teacherMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse getTeacherDetail(Long teacherId) {
        List<ClassroomAssignmentView> assignments = classSubjectRepository.findAssignmentsByTeacherId(teacherId);
        if (assignments.isEmpty()) {
            // Check if teacher exists
            Teacher teacher = teacherRepository.findAdminDetailById(teacherId)
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
            // Return empty assignments
            return TeacherResponse.builder()
                    .id(teacher.getId())
                    .username(teacher.getUser().getUsername())
                    .assignments(Collections.emptyList())
                    .createdAt(teacher.getCreatedAt())
                    .updatedAt(teacher.getUpdatedAt())
                    .build();
        }

        return teacherMapper.toResponseWithAssignments(assignments);
    }

    @Override
    @Transactional
    public CreateTeacherResponse createTeacher(TeacherRequest request) {
        validateUsernameAvailable(request.getUsername());

        GeneratedPassword password = passwordService.createPassword(request.getPassword());

        User user = createUser(request, password.encodedPassword());
        Teacher teacher = createTeacherEntity(user);

        Teacher saved = teacherRepository.save(teacher);

        CreateTeacherResponse response = teacherMapper.toCreateResponse(saved);
        // Only expose generated password when one was created
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            response.setGeneratedPassword(password.rawPassword());
        }

        return response;
    }

    @Override
    @Transactional
    public TeacherResponse updateTeacher(Long teacherId, TeacherRequest request) {

        Teacher teacher = findTeacher(teacherId);
        User user = teacher.getUser();

        validateUsernameAvailable(request.getUsername(), user.getId());
        user.setUsername(request.getUsername());

        userRepository.save(user);
        Teacher saved = teacherRepository.save(teacher);
        return teacherMapper.toUpdateResponse(saved);
    }

    @Override
    @Transactional
    public void deleteTeacher(Long teacherId) {
        Teacher teacher = findTeacher(teacherId);

        if (classSubjectRepository.existsByTeacherId(teacherId)) {
            throw new BusinessConflictException("Cannot delete teacher while assigned to classes/subjects. Unassign first.");
        }

        User user = teacher.getUser();
        teacherRepository.delete(teacher);
        userRepository.delete(user);
    }

    private Teacher findTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    private User createUser(TeacherRequest request, String encodedPassword) {
        User user = new User();

        user.setUsername(request.getUsername());
        user.setRole(Role.TEACHER);
        user.setPassword(encodedPassword);

        return userRepository.save(user);
    }

    private Teacher createTeacherEntity(User user) {
        Teacher teacher = new Teacher();
        teacher.setUser(user);

        return teacher;
    }

    private void validateUsernameAvailable(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessConflictException("Username already exists");
        }
    }

    private void validateUsernameAvailable(String username, Long currentUserId) {
        if (userRepository.existsByUsernameAndIdNot(username, currentUserId)) {
            throw new BusinessConflictException("Username already exists");
        }
    }
}
