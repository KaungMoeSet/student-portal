package org.manulife.studentportal.controller;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsStudent;
import org.manulife.studentportal.dto.student.*;
import org.manulife.studentportal.service.StudentResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/me")
@IsStudent
@RequiredArgsConstructor
public class StudentController {

    private final StudentResultService studentResultService;

    @GetMapping("/exams")
    public ResponseEntity<List<ExamWithMarksDto>> getMyExamsWithMarks() {
        return ResponseEntity.ok(studentResultService.getExamsWithMarks());
    }

    @GetMapping("/subject-grades")
    public ResponseEntity<List<SubjectGradeDto>> getMySubjectGrades() {
        return ResponseEntity.ok(studentResultService.getSubjectGrades());
    }

    @GetMapping("/overall-grade")
    public ResponseEntity<OverallGradeDto> getMyOverallGrade() {
        return ResponseEntity.ok(studentResultService.getOverallGrade());
    }

    @GetMapping("/overview")
    public ResponseEntity<StudentOverviewResponse> getMyOverview() {
        return ResponseEntity.ok(studentResultService.getOverview());
    }
}
