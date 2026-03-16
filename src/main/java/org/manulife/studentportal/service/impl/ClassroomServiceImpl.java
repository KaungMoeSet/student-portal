package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.classroom.ClassroomDetailResponse;
import org.manulife.studentportal.dto.classroom.ClassroomRequest;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.entity.Classroom;
import org.manulife.studentportal.entity.Student;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.ClassroomMapper;
import org.manulife.studentportal.repository.ClassSubjectRepository;
import org.manulife.studentportal.repository.ClassroomRepository;
import org.manulife.studentportal.repository.ExamCycleRepository;
import org.manulife.studentportal.service.ClassroomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomRepository classroomRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final ExamCycleRepository examCycleRepository;
    private final ClassroomMapper classroomMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ClassroomResponse> getAllClassrooms(Pageable pageable) {
        return classroomRepository.findAll(pageable)
                .map(classroomMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ClassroomDetailResponse getClassroomDetail(Long classroomId) {
        Classroom classroom = classroomRepository.findAdminDetailById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + classroomId));

        List<Student> students = classroom.getStudents();
        var assignments = classSubjectRepository.findAssignmentsByClassroomId(classroomId);

        return classroomMapper.toClassroomDetailResponse(classroom, assignments, students);
    }

    @Override
    @Transactional
    public ClassroomResponse createClassroom(ClassroomRequest request) {
        validateClassroomNameAvailable(request.getName());

        Classroom classroom = new Classroom();
        classroom.setName(request.getName());

        Classroom saved = classroomRepository.save(classroom);
        return classroomMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ClassroomResponse updateClassroom(Long classroomId, ClassroomRequest request) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + classroomId));

        validateClassroomNameAvailable(request.getName(), classroomId);

        classroom.setName(request.getName());

        return classroomMapper.toResponse(classroomRepository.save(classroom));
    }

    @Override
    @Transactional
    public void deleteClassroom(Long classroomId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with id: " + classroomId));

        if (!classroom.getStudents().isEmpty() || classSubjectRepository.existsByClassroomId(classroomId)
                || examCycleRepository.existsByClassroomId(classroomId)) {
            throw new BusinessConflictException("Cannot delete classroom that's in use");
        }

        classroomRepository.deleteById(classroomId);
    }

    private void validateClassroomNameAvailable(String name) {
        if (classroomRepository.existsByName(name)) {
            throw new BusinessConflictException("Classroom name already exists");
        }
    }

    private void validateClassroomNameAvailable(String name, Long classroomId) {
        if (classroomRepository.existsByNameAndIdNot(name, classroomId)) {
            throw new BusinessConflictException("Classroom name already exists");
        }
    }
}
