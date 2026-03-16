package org.manulife.studentportal.controller;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.student.ExamWithMarksDto;
import org.manulife.studentportal.dto.student.OverallGradeDto;
import org.manulife.studentportal.dto.student.StudentOverviewResponse;
import org.manulife.studentportal.dto.student.SubjectGradeDto;
import org.manulife.studentportal.service.StudentResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/students/{studentId}")
@IsAdmin
@RequiredArgsConstructor
public class AdminStudentSupportController {

    private final StudentResultService studentResultService;

    @GetMapping("/exams")
    public ResponseEntity<List<ExamWithMarksDto>> getStudentExams(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentResultService.getExamsWithMarks(studentId));
    }

    @GetMapping("/subject-grades")
    public ResponseEntity<List<SubjectGradeDto>> getStudentSubjectGrades(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentResultService.getSubjectGrades(studentId));
    }

    @GetMapping("/overall-grade")
    public ResponseEntity<OverallGradeDto> getStudentOverallGrade(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentResultService.getOverallGrade(studentId));
    }

    @GetMapping("/overview")
    public ResponseEntity<StudentOverviewResponse> getStudentOverview(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentResultService.getOverview(studentId));
    }
}
