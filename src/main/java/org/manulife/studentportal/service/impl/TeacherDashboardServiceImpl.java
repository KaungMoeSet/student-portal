package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.dto.exam.ExamResponse;
import org.manulife.studentportal.dto.marks.MarkActionResponse;
import org.manulife.studentportal.dto.marks.MarkRequest;
import org.manulife.studentportal.dto.student.StudentResponse;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.dto.student.StudentExamResult;
import org.manulife.studentportal.dto.student.StudentSubjectInfo;
import org.manulife.studentportal.dto.teacher.TeacherOverviewResponse;
import org.manulife.studentportal.entity.*;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.mapper.ClassroomMapper;
import org.manulife.studentportal.mapper.ExamMapper;
import org.manulife.studentportal.mapper.StudentMapper;
import org.manulife.studentportal.mapper.SubjectMapper;
import org.manulife.studentportal.mapper.TeacherMapper;
import org.manulife.studentportal.repository.ClassSubjectRepository;
import org.manulife.studentportal.repository.ExamSubjectRepository;
import org.manulife.studentportal.repository.MarkRepository;
import org.manulife.studentportal.repository.StudentRepository;
import org.manulife.studentportal.repository.projection.StudentMarkView;
import org.manulife.studentportal.repository.projection.ExamScheduleView;
import org.manulife.studentportal.repository.projection.ClassroomAssignmentView;
import org.manulife.studentportal.service.TeacherDashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherDashboardServiceImpl implements TeacherDashboardService {

    private final TeacherAccessHelper teacherAccessHelper;
    private final StudentRepository studentRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final MarkRepository markRepository;
    private final StudentMapper studentMapper;
    private final ClassroomMapper classroomMapper;
    private final SubjectMapper subjectMapper;
    private final ExamMapper examMapper;
    private final TeacherMapper teacherMapper;

    @Override
    @Transactional(readOnly = true)
    public TeacherOverviewResponse getOverview() {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();

        List<ClassroomAssignmentView> assignments = classSubjectRepository.findAssignmentsByTeacherId(teacher.getId());
        Set<ClassroomResponse> classes = classroomMapper.toClassroomResponseSet(assignments);
        Set<SubjectResponse> subjects = subjectMapper.toSubjectResponseSet(assignments);

        Set<Long> classroomIds = assignments.stream()
                .map(ClassroomAssignmentView::getClassroomId)
                .collect(Collectors.toSet());

        int studentCount = classroomIds.isEmpty()
                ? 0
                : Math.toIntExact(studentRepository.countByClassroomIdIn(classroomIds));

        List<ExamScheduleView> upcomingExamViews = examSubjectRepository.findScheduleByTeacherId(teacher.getId()).stream()
                .filter(exam -> exam.getStartTime() != null && !exam.getStartTime().isBefore(LocalDateTime.now()))
                .sorted(Comparator.comparing(ExamScheduleView::getStartTime))
                .toList();

        List<ExamResponse> upcomingExams = examMapper.toResponseList(upcomingExamViews);

        return teacherMapper.toOverviewResponse(teacher, assignments, classes, subjects, studentCount, upcomingExams);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<ClassroomResponse> getAssignedClasses() {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();

        List<ClassroomAssignmentView> assignments = classSubjectRepository.findAssignmentsByTeacherId(teacher.getId());
        log.info("Teacher {} has {} class assignments", teacher.getUser().getUsername(), assignments.size());

        Set<ClassroomResponse> classrooms = classroomMapper.toClassroomResponseSet(assignments);
        Set<Long> classroomIds = classrooms.stream().map(ClassroomResponse::getId).collect(Collectors.toSet());

        if (classroomIds.isEmpty()) {
            return classrooms;
        }

        Map<Long, List<StudentResponse>> studentsByClassroom = studentRepository.findByClassroomIdIn(classroomIds).stream()
                .collect(Collectors.groupingBy(
                        student -> student.getClassroom().getId(),
                        Collectors.mapping(studentMapper::toStudentResponse, Collectors.toList())
                ));

        return classrooms.stream()
                .map(classroom -> ClassroomResponse.builder()
                        .id(classroom.getId())
                        .name(classroom.getName())
                        .students(studentsByClassroom.getOrDefault(classroom.getId(), List.of()))
                        .build())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Set<SubjectResponse> getAssignedSubjects() {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();

        List<ClassroomAssignmentView> assignments = classSubjectRepository.findAssignmentsByTeacherId(teacher.getId());
        log.info("Teacher {} has {} subject assignments", teacher.getUser().getUsername(), assignments.size());
        return subjectMapper.toSubjectResponseSet(assignments);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> getStudentsInClassroom(Long classroomId, Pageable pageable) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();
        teacherAccessHelper.assertAssignedToClassroom(teacher.getId(), classroomId, "Access denied to this classroom");
        log.info("Teacher {} is assigned to classroom {}", teacher.getUser().getUsername(), classroomId);

        Page<Student> students = studentRepository.findByClassroomId(classroomId, pageable);
        List<Long> studentUserIds = students.stream()
                .map(student -> student.getUser().getId())
                .toList();

        Map<Long, List<StudentMarkView>> markViewsByStudentUserId =
                studentUserIds.isEmpty()
                        ? Map.of()
                        : markRepository.findViewsByStudentUserIdsAndClassroomIdAndTeacherId(studentUserIds, classroomId, teacher.getId())
                        .stream()
                        .collect(Collectors.groupingBy(StudentMarkView::getStudentUserId));

        log.info("Teacher {} has {} students in classroom {}", teacher.getUser().getUsername(), students.getTotalElements(), classroomId);
        return students.map(student -> toTeacherClassStudentResponse(
                student,
                markViewsByStudentUserId.getOrDefault(student.getUser().getId(), List.of())
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getClassroomExams(Long classroomId) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();
        teacherAccessHelper.assertAssignedToClassroom(teacher.getId(), classroomId, "Access denied to this classroom");

        List<ExamScheduleView> exams = examSubjectRepository.findScheduleByTeacherIdAndClassroomId(teacher.getId(), classroomId);
        log.info("Teacher {} has {} exams in classroom {}", teacher.getUser().getUsername(), exams.size(), classroomId);
        return examMapper.toResponseList(exams);
    }

    @Override
    @Transactional
    public MarkActionResponse submitMarks(Long examId, List<MarkRequest> requests) {
        ExamSubject exam = findTeacherOwnedExam(examId);

        if (requests == null || requests.isEmpty()) {
            return MarkActionResponse.builder()
                    .examId(examId)
                    .message("No marks submitted")
                    .affectedCount(0)
                    .build();
        }

        // Ensure students belong to the classroom for this exam's class-subject
        Long classroomId = exam.getClassSubject().getClassroom().getId();

        List<Long> studentIds = requests.stream().map(MarkRequest::getStudentId).toList();
        List<Student> students = studentRepository.findByClassroomIdAndIdIn(classroomId, studentIds);

        if (students.isEmpty()) {
            return MarkActionResponse.builder()
                    .examId(examId)
                    .message("No valid students found for this classroom")
                    .affectedCount(0)
                    .skippedCount(requests.size())
                    .build();
        }

        // Map for quick lookup
        var studentMap = students.stream()
                .collect(Collectors.toMap(Student::getId, s -> s));
        var existingMarksByStudentId = markRepository.findByExamSubjectIdAndStudentIdIn(examId, studentMap.keySet()).stream()
                .collect(Collectors.toMap(mark -> mark.getStudent().getId(), mark -> mark, (left, right) -> left));

        List<Mark> marksToSave = new java.util.ArrayList<>();
        int createdCount = 0;
        int updatedCount = 0;
        int skippedCount = 0;
        for (MarkRequest req : requests) {
            Student student = studentMap.get(req.getStudentId());
            if (student == null) {
                skippedCount++;
                continue; // ignore invalid studentId not in classroom
            }

            Mark existing = existingMarksByStudentId.get(student.getId());
            if (existing != null) {
                updatedCount++;
            } else {
                createdCount++;
            }
            Mark mark = existing == null ? new Mark() : existing;
            mark.setStudent(student);
            mark.setExamSubject(exam);
            mark.setScore(validateRequestedScore(exam, req));
            marksToSave.add(mark);
        }

        markRepository.saveAll(marksToSave);

        return MarkActionResponse.builder()
                .examId(examId)
                .message("Marks submitted successfully")
                .affectedCount(marksToSave.size())
                .createdCount(createdCount)
                .updatedCount(updatedCount)
                .skippedCount(skippedCount)
                .build();
    }

    @Override
    @Transactional
    public MarkActionResponse updateMarks(Long examId, List<MarkRequest> requests) {
        ExamSubject exam = findTeacherOwnedExam(examId);

        if (requests == null || requests.isEmpty()) {
            return MarkActionResponse.builder()
                    .examId(examId)
                    .message("No marks to update")
                    .affectedCount(0)
                    .build();
        }

        Long classroomId = exam.getClassSubject().getClassroom().getId();
        int updatedCount = 0;

        List<Long> requestedStudentIds = requests.stream().map(MarkRequest::getStudentId).toList();
        Map<Long, Student> studentsById = studentRepository.findByIdIn(requestedStudentIds).stream()
                .collect(Collectors.toMap(Student::getId, student -> student));

        Map<Long, Mark> marksByStudentId = markRepository.findByExamSubjectIdAndStudentIdIn(examId, requestedStudentIds).stream()
                .collect(Collectors.toMap(mark -> mark.getStudent().getId(), mark -> mark, (left, right) -> left));

        for (MarkRequest req : requests) {
            Student student = Optional.ofNullable(studentsById.get(req.getStudentId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

            if (student.getClassroom() == null || !Objects.equals(student.getClassroom().getId(), classroomId)) {
                throw new AccessDeniedException("Cannot update mark for student outside this exam classroom");
            }

            Mark mark = Optional.ofNullable(marksByStudentId.get(req.getStudentId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Mark not found for this student and exam"));
            mark.setScore(validateRequestedScore(exam, req));
            updatedCount++;
        }

        markRepository.saveAll(marksByStudentId.values());

        return MarkActionResponse.builder()
                .examId(examId)
                .message("Marks updated successfully")
                .affectedCount(updatedCount)
                .updatedCount(updatedCount)
                .build();
    }

    @Override
    @Transactional
    public MarkActionResponse deleteMark(Long examId, Long studentId) {
        findTeacherOwnedExam(examId);

        Mark mark = markRepository.findByStudentIdAndExamSubjectId(studentId, examId)
                .orElseThrow(() -> new ResourceNotFoundException("Mark not found for this student and exam"));
        markRepository.delete(mark);

        return MarkActionResponse.builder()
                .examId(examId)
                .studentId(studentId)
                .message("Mark deleted successfully")
                .affectedCount(1)
                .deletedCount(1)
                .build();
    }

    private StudentResponse toTeacherClassStudentResponse(Student student,
                                                          List<StudentMarkView> markViews) {

        List<StudentSubjectInfo> subjects = markViews.stream()
                .collect(Collectors.toMap(
                        StudentMarkView::getSubjectId,
                        view -> StudentSubjectInfo.builder()
                                .subject(view.getSubjectName())
                                .subjectCode(view.getSubjectCode())
                                .teacher(view.getTeacherUsername())
                                .build(),
                        (a, b) -> a,
                        LinkedHashMap::new
                ))
                .values()
                .stream()
                .toList();

        List<StudentExamResult> examResults = markViews.stream()
                .map(view -> StudentExamResult.builder()
                        .examCycle(view.getExamCycleName())
                        .subject(view.getSubjectName())
                        .score(view.getMarksObtained())
                        .maxMarks(view.getMaxMarks())
                        .build())
                .toList();

        return StudentResponse.builder()
                .id(student.getId())
                .username(student.getUser().getUsername())
                .classroom(student.getClassroom() == null ? null : student.getClassroom().getName())
                .subjects(subjects)
                .examResults(examResults)
                .build();
    }

    private ExamSubject findTeacherOwnedExam(Long examId) {
        Teacher teacher = teacherAccessHelper.requireCurrentTeacher();
        return teacherAccessHelper.requireOwnedExam(teacher.getId(), examId, "Cannot mark this exam", "Exam not found");
    }

    private int validateRequestedScore(ExamSubject exam, MarkRequest request) {
        double marks = request.getMarksObtained();
        if (marks < 0) {
            throw new BusinessConflictException("Marks must be zero or greater.");
        }

        if (marks % 1 != 0) {
            throw new BusinessConflictException("Marks must be a whole number.");
        }

        if (exam.getMaxMarks() != null && marks > exam.getMaxMarks()) {
            throw new BusinessConflictException("Marks cannot exceed exam max marks.");
        }

        return (int) marks;
    }
}
