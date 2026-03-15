package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsTeacher;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.dto.exam.*;
import org.manulife.studentportal.dto.marks.MarkActionResponse;
import org.manulife.studentportal.dto.marks.MarkRequest;
import org.manulife.studentportal.dto.student.StudentResponse;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.dto.teacher.TeacherOverviewResponse;
import org.manulife.studentportal.service.TeacherDashboardService;
import org.manulife.studentportal.service.TeacherExamService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/teacher/me")
@IsTeacher
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherDashboardService dashboardService;
    private final TeacherExamService teacherExamService;

    @GetMapping("/overview")
    public ResponseEntity<TeacherOverviewResponse> getOverview() {
        return ResponseEntity.ok(dashboardService.getOverview());
    }

    @GetMapping("/classes")
    public ResponseEntity<Set<ClassroomResponse>> getAssignedClasses() {
        return ResponseEntity.ok(dashboardService.getAssignedClasses());
    }

    @GetMapping("/classes/{classId}/students")
    public ResponseEntity<Page<StudentResponse>> getStudentsInClass(@PathVariable Long classId,
                                                                    @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(dashboardService.getStudentsInClass(classId, pageable));
    }

    @GetMapping(value = "/classes/{classId}/exams")
    public ResponseEntity<List<ExamResponse>> getMyExams(@PathVariable Long classId) {
        return ResponseEntity.ok(dashboardService.getMyExams(classId));
    }

    @PostMapping("/exam-cycles")
    public ResponseEntity<ExamCycleResponse> createExamCycle(@Valid @RequestBody ExamCycleRequest request) {
        return ResponseEntity.ok(teacherExamService.createExamCycle(request));
    }

    @PutMapping("/exam-cycles/{cycleId}")
    public ResponseEntity<ExamCycleResponse> updateExamCycle(@PathVariable Long cycleId,
                                                             @Valid @RequestBody ExamCycleRequest request) {
        return ResponseEntity.ok(teacherExamService.updateExamCycle(cycleId, request));
    }

    @DeleteMapping("/exam-cycles/{cycleId}")
    public ResponseEntity<Object> deleteExamCycle(@PathVariable Long cycleId) {
        teacherExamService.deleteExamCycle(cycleId);
        return ResponseEntity.ok("Successfully deleted exam cycle");
    }

    @PostMapping("/exam-cycles/subjects")
    public ResponseEntity<ExamSubjectResponse> addExamSubject(@Valid @RequestBody ExamSubjectRequest request) {
        return ResponseEntity.ok(teacherExamService.createExamSubject(request));
    }

    @DeleteMapping("/exam-cycles/subjects/{examSubjectId}")
    public ResponseEntity<Object> removeExamSubject(@PathVariable Long examSubjectId) {
        teacherExamService.removeExamSubject(examSubjectId);
        return ResponseEntity.ok("Successfully deleted exam subject");
    }

    @GetMapping("/subjects")
    public ResponseEntity<Set<SubjectResponse>> getAssignedSubjects() {
        return ResponseEntity.ok(dashboardService.getAssignedSubjects());
    }

    @PostMapping("/exams/{examId}/marks")
    public ResponseEntity<MarkActionResponse> createMarks(@PathVariable Long examId, @Valid @RequestBody List<MarkRequest> request) {
        return ResponseEntity.ok(dashboardService.submitMarks(examId, request));
    }

    @PutMapping("/exams/{examId}/marks")
    public ResponseEntity<MarkActionResponse> updateMarks(@PathVariable Long examId, @Valid @RequestBody List<MarkRequest> request) {
        return ResponseEntity.ok(dashboardService.updateMarks(examId, request));
    }

    @DeleteMapping("/exams/{examId}/marks/{studentId}")
    public ResponseEntity<MarkActionResponse> deleteMark(@PathVariable Long examId, @PathVariable Long studentId) {
        return ResponseEntity.ok(dashboardService.deleteMark(examId, studentId));
    }
}
