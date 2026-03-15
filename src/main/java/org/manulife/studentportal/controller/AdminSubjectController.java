package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.subject.SubjectRequest;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.manulife.studentportal.service.SubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/subjects")
@IsAdmin
@RequiredArgsConstructor
public class AdminSubjectController {

    private final SubjectService subjectService;

    @PostMapping
    public ResponseEntity<SubjectResponse> createSubject(@Valid @RequestBody SubjectRequest request) {
        SubjectResponse subjectResponse = subjectService.createSubject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(subjectResponse);
    }

    @GetMapping
    public ResponseEntity<Page<SubjectResponse>> getSubjects(Pageable pageable) {
        return ResponseEntity.ok(subjectService.getAllSubjects(pageable));
    }

    @GetMapping("/{subjectId}")
    public ResponseEntity<SubjectResponse> getSubjectById(@PathVariable Long subjectId) {
        return ResponseEntity.ok(subjectService.getSubjectById(subjectId));
    }

    @PutMapping("/{subjectId}")
    public ResponseEntity<SubjectResponse> updateSubject(@PathVariable Long subjectId, @Valid @RequestBody SubjectRequest request) {
        SubjectResponse subjectResponse = subjectService.updateSubject(subjectId, request);
        return ResponseEntity.ok(subjectResponse);
    }

    @DeleteMapping("/{subjectId}")
    public ResponseEntity<Object> deleteSubject(@PathVariable Long subjectId) {
        subjectService.deleteSubject(subjectId);
        return ResponseEntity.ok("Successfully deleted subject");
    }
}
