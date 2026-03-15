package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.classroom.ClassroomDetailResponse;
import org.manulife.studentportal.dto.classroom.ClassroomRequest;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.entity.Classroom;
import org.manulife.studentportal.entity.Student;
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
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with classroomId: " + classroomId));

        List<Student> students = classroom.getStudents();
        var assignments = classSubjectRepository.findAssignmentsByClassroomId(classroomId);

        return classroomMapper.toClassroomDetailResponse(classroom, assignments, students);
    }

    @Override
    public ClassroomResponse createClass(ClassroomRequest request) {
        Classroom classroom = new Classroom();
        classroom.setName(request.getName());

        Classroom saved = classroomRepository.save(classroom);
        return classroomMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ClassroomResponse updateClass(Long classroomId, ClassroomRequest request) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with classroomId: " + classroomId));

        classroom.setName(request.getName());

        return classroomMapper.toResponse(classroomRepository.save(classroom));
    }

    @Override
    @Transactional
    public void deleteClass(Long classroomId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found with classroomId: " + classroomId));

        if (!classroom.getStudents().isEmpty() || classSubjectRepository.existsByClassroomId(classroomId)
                || examCycleRepository.existsByClassroomId(classroomId)) {
            throw new IllegalStateException("Cannot delete classroom that's in use");
        }

        classroomRepository.deleteById(classroomId);
    }
}
