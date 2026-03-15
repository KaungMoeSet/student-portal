package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.exam.ExamCycleRequest;
import org.manulife.studentportal.dto.exam.ExamCycleResponse;
import org.manulife.studentportal.dto.exam.ExamSubjectRequest;
import org.manulife.studentportal.dto.exam.ExamSubjectResponse;
import org.manulife.studentportal.service.ExamCycleService;
import org.manulife.studentportal.service.ExamSubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/exam-cycles")
@IsAdmin
@RequiredArgsConstructor
public class AdminExamController {

    private final ExamCycleService examCycleService;
    private final ExamSubjectService examSubjectService;

    // Exam cycles
    @PostMapping
    public ResponseEntity<ExamCycleResponse> createExamCycle(@Valid @RequestBody ExamCycleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(examCycleService.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<ExamCycleResponse>> listExamCycles(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(examCycleService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExamCycleResponse> getExamCycleDetail(@PathVariable Long id) {
        return ResponseEntity.ok(examCycleService.getExamCycleDetail(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExamCycleResponse> updateExamCycle(@PathVariable Long id,
                                                             @Valid @RequestBody ExamCycleRequest request) {
        return ResponseEntity.ok(examCycleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteExamCycle(@PathVariable Long id) {
        examCycleService.delete(id);
        return ResponseEntity.ok("Successfully deleted exam cycle");
    }

    // Exam subjects
    @PostMapping("/subjects")
    public ResponseEntity<ExamSubjectResponse> addExamSubject(@Valid @RequestBody ExamSubjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(examSubjectService.create(request));
    }

    @DeleteMapping("/subjects/{id}")
    public ResponseEntity<Object> removeExamSubject(@PathVariable Long id) {
        examSubjectService.delete(id);
        return ResponseEntity.ok("Successfully deleted exam subject");
    }
}
