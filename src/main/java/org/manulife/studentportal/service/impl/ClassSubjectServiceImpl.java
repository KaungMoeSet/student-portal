package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.teacher.AssignTeacherRequest;
import org.manulife.studentportal.dto.teacher.ClassSubjectResponse;
import org.manulife.studentportal.entity.ClassSubject;
import org.manulife.studentportal.entity.Classroom;
import org.manulife.studentportal.entity.Subject;
import org.manulife.studentportal.entity.Teacher;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.ClassSubjectMapper;
import org.manulife.studentportal.repository.ClassSubjectRepository;
import org.manulife.studentportal.repository.ClassroomRepository;
import org.manulife.studentportal.repository.ExamSubjectRepository;
import org.manulife.studentportal.repository.SubjectRepository;
import org.manulife.studentportal.repository.TeacherRepository;
import org.manulife.studentportal.service.ClassSubjectService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClassSubjectServiceImpl implements ClassSubjectService {

    private final ClassSubjectRepository classSubjectRepository;
    private final ClassroomRepository classroomRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final ClassSubjectMapper classSubjectMapper;

    @Override
    @Transactional
    public ClassSubjectResponse createAssignment(AssignTeacherRequest request) {
        Classroom classroom = classroomRepository.findById(request.getClassroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        ClassSubject classSubject = new ClassSubject();
        classSubject.setClassroom(classroom);
        classSubject.setSubject(subject);
        classSubject.setTeacher(teacher);

        try {
            classSubject = classSubjectRepository.save(classSubject);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessConflictException("This classroom already has a teacher for this subject");
        }

        return classSubjectMapper.toResponse(classSubject);
    }

    @Override
    @Transactional
    public void deleteAssignment(Long classSubjId) {
        ClassSubject classSubject = classSubjectRepository.findById(classSubjId)
                .orElseThrow(() -> new ResourceNotFoundException("ClassSubject not found"));

        if (examSubjectRepository.existsByClassSubjectId(classSubjId)) {
            throw new BusinessConflictException("Cannot unassign teacher: exams are scheduled for this class/subject.");
        }

        classSubjectRepository.delete(classSubject);
    }
}
