package org.manulife.studentportal.service.impl;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.student.ExamWithMarksDto;
import org.manulife.studentportal.dto.student.OverallGradeDto;
import org.manulife.studentportal.dto.student.StudentOverviewResponse;
import org.manulife.studentportal.dto.student.SubjectGradeDto;
import org.manulife.studentportal.entity.Student;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.repository.*;
import org.manulife.studentportal.repository.projection.StudentMarkView;
import org.manulife.studentportal.security.CustomUserDetails;
import org.manulife.studentportal.service.StudentResultService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentResultServiceImpl implements StudentResultService {

    private final StudentRepository studentRepo;
    private final MarkRepository markRepo;
    private final ClassSubjectRepository classSubjectRepo;

    @Override
    public List<ExamWithMarksDto> getExamsWithMarks() {
        Long userId = getCurrentUserId();
        List<StudentMarkView> marks = markRepo.findViewsByStudentUserId(userId);

        return marks.stream()
                .map(this::toExamWithMarksDto)
                .toList();
    }

    @Override
    public List<SubjectGradeDto> getSubjectGrades() {
        Long userId = getCurrentUserId();
        List<StudentMarkView> marks = markRepo.findViewsByStudentUserId(userId);

        Map<Long, List<StudentMarkView>> marksBySubject = marks.stream()
                .collect(Collectors.groupingBy(StudentMarkView::getSubjectId));

        return marksBySubject.entrySet().stream()
                .map(this::toSubjectGradeDto)
                .toList();
    }

    @Override
    public OverallGradeDto getOverallGrade() {
        Long userId = getCurrentUserId();
        List<StudentMarkView> marks = markRepo.findViewsByStudentUserId(userId);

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

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails user)) {
            throw new AccessDeniedException("Unauthenticated");
        }

        return user.getId();
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        return "F";
    }

    private double calculatePercentage(StudentMarkView mark) {
        return (mark.getMarksObtained().doubleValue() / mark.getMaxMarks()) * 100;
    }

    private ExamWithMarksDto toExamWithMarksDto(StudentMarkView mark) {
        double percentage = calculatePercentage(mark);

        return ExamWithMarksDto.builder()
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
    public StudentOverviewResponse getOverview() {
        Long userId = getCurrentUserId();
        Student student = studentRepo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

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
