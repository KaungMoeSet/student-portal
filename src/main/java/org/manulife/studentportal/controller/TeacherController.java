package org.manulife.studentportal.controller;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsTeacher;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.dto.exam.ExamResponse;
import org.manulife.studentportal.dto.marks.MarkRequest;
import org.manulife.studentportal.dto.student.StudentResponse;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.service.TeacherDashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/teacher/me")
@IsTeacher
@RequiredArgsConstructor
public class TeacherDashboardController {

    private final TeacherDashboardService dashboardService;

    @GetMapping("/classes")
    public ResponseEntity<Set<ClassroomResponse>> getAssignedClasses() {
        return ResponseEntity.ok(dashboardService.getAssignedClasses());
    }

    @GetMapping("/classes/{classId}/students")
    public ResponseEntity<Page<StudentResponse>> getStudentsInClass(@PathVariable Long classId,
                                                                    @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(dashboardService.getStudentsInClass(classId, pageable));
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentResponse>> getMyStudents() {
        return ResponseEntity.ok(dashboardService.getMyStudents());
    }

    @GetMapping("/subjects")
    public ResponseEntity<Set<SubjectResponse>> getAssignedSubjects() {
        return ResponseEntity.ok(dashboardService.getAssignedSubjects());
    }

    @GetMapping("/exams")
    public ResponseEntity<List<ExamResponse>> getMyExams() {
        return ResponseEntity.ok(dashboardService.getMyExams());
    }

    @PostMapping("/exams/{examId}/marks")
    public ResponseEntity<Void> submitMarks(@PathVariable Long examId, @RequestBody List<MarkRequest> request) {
        dashboardService.submitMarks(examId, request);
        return ResponseEntity.ok().build();
    }
}
