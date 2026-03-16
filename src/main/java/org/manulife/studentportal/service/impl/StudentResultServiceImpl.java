package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.student.ExamWithMarksDto;
import org.manulife.studentportal.dto.student.OverallGradeDto;
import org.manulife.studentportal.dto.student.StudentOverviewResponse;
import org.manulife.studentportal.dto.student.SubjectGradeDto;
import org.manulife.studentportal.entity.Student;
import org.manulife.studentportal.repository.*;
import org.manulife.studentportal.repository.projection.StudentMarkView;
import org.manulife.studentportal.service.StudentResultService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentResultServiceImpl implements StudentResultService {

    private final MarkRepository markRepo;
    private final ClassSubjectRepository classSubjectRepo;
    private final StudentAccessHelper studentAccessHelper;

    @Override
    @Transactional(readOnly = true)
    public List<ExamWithMarksDto> getExamsWithMarks() {
        return buildExamWithMarks(loadCurrentStudentMarks());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamWithMarksDto> getExamsWithMarks(Long studentId) {
        return buildExamWithMarks(loadStudentMarks(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectGradeDto> getSubjectGrades() {
        return buildSubjectGrades(loadCurrentStudentMarks());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubjectGradeDto> getSubjectGrades(Long studentId) {
        return buildSubjectGrades(loadStudentMarks(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    public OverallGradeDto getOverallGrade() {
        return buildOverallGrade(loadCurrentStudentMarks());
    }

    @Override
    @Transactional(readOnly = true)
    public OverallGradeDto getOverallGrade(Long studentId) {
        return buildOverallGrade(loadStudentMarks(studentId));
    }

    private OverallGradeDto buildOverallGrade(List<StudentMarkView> marks) {

        if (marks.isEmpty()) {
            return OverallGradeDto.builder().grade(null).overallPercentage(null).build();
        }

        double overall = marks.stream()
                .mapToDouble(this::calculatePercentage)
                .average().orElse(0.0);

        return OverallGradeDto.builder()
                .overallPercentage(overall)
                .grade(calculateGrade(overall))
                .build();
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        return "F";
    }

    private double calculatePercentage(StudentMarkView mark) {
        if (mark.getMaxMarks() == null || mark.getMaxMarks() <= 0) {
            return 0.0;
        }
        return (mark.getMarksObtained().doubleValue() / mark.getMaxMarks()) * 100;
    }

    private ExamWithMarksDto toExamWithMarksDto(StudentMarkView mark) {
        double percentage = calculatePercentage(mark);

        return ExamWithMarksDto.builder()
                .examSubjectId(mark.getExamSubjectId())
                .examId(mark.getExamSubjectId())
                .examName(mark.getExamCycleName())
                .examDate(mark.getStartTime())
                .subjectName(mark.getSubjectName())
                .subjectCode(mark.getSubjectCode())
                .maxMarks(mark.getMaxMarks().doubleValue())
                .marksObtained(mark.getMarksObtained().doubleValue())
                .grade(calculateGrade(percentage))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentOverviewResponse getOverview() {
        return buildOverview(studentAccessHelper.requireCurrentStudentOverview());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentOverviewResponse getOverview(Long studentId) {
        return buildOverview(studentAccessHelper.requireStudentById(studentId));
    }

    private StudentOverviewResponse buildOverview(Student student) {

        StudentOverviewResponse.ClassroomInfo classroomInfo = null;
        List<StudentOverviewResponse.SubjectTeacherInfo> subjects = List.of();

        if (student.getClassroom() != null) {
            classroomInfo = StudentOverviewResponse.ClassroomInfo.builder()
                    .id(student.getClassroom().getId())
                    .name(student.getClassroom().getName())
                    .build();

            subjects = classSubjectRepo.findAssignmentsByClassroomId(student.getClassroom().getId()).stream()
                    .map(a -> StudentOverviewResponse.SubjectTeacherInfo.builder()
                            .subject(a.getSubjectName())
                            .subjectCode(a.getSubjectCode())
                            .teacher(a.getTeacherUsername())
                            .build())
                    .toList();
        }

        return StudentOverviewResponse.builder()
                .studentId(student.getId())
                .username(student.getUser().getUsername())
                .classroom(classroomInfo)
                .subjects(subjects)
                .build();
    }

    private List<StudentMarkView> loadCurrentStudentMarks() {
        Long userId = studentAccessHelper.requireCurrentUserId();
        return markRepo.findViewsByStudentUserId(userId);
    }

    private List<StudentMarkView> loadStudentMarks(Long studentId) {
        Student student = studentAccessHelper.requireStudentById(studentId);
        return markRepo.findViewsByStudentUserId(student.getUser().getId());
    }

    private List<ExamWithMarksDto> buildExamWithMarks(List<StudentMarkView> marks) {
        return marks.stream()
                .map(this::toExamWithMarksDto)
                .toList();
    }

    private List<SubjectGradeDto> buildSubjectGrades(List<StudentMarkView> marks) {
        Map<Long, List<StudentMarkView>> marksBySubject = marks.stream()
                .collect(Collectors.groupingBy(StudentMarkView::getSubjectId));

        return marksBySubject.entrySet().stream()
                .map(this::toSubjectGradeDto)
                .toList();
    }

    private SubjectGradeDto toSubjectGradeDto(Map.Entry<Long, List<StudentMarkView>> entry) {
        List<StudentMarkView> subjectMarks = entry.getValue();

        double avg = subjectMarks.stream()
                .mapToDouble(this::calculatePercentage)
                .average()
                .orElse(0);

        return SubjectGradeDto.builder()
                .subjectId(subjectMarks.get(0).getSubjectId())
                .subjectName(subjectMarks.get(0).getSubjectName())
                .subjectCode(subjectMarks.get(0).getSubjectCode())
                .averagePercentage(avg)
                .grade(calculateGrade(avg))
                .build();
    }

}
