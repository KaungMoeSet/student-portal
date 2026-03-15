package org.manulife.studentportal.controller;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.subject.SubjectRequest;
import org.manulife.studentportal.dto.subject.SubjectResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService subjectService;

    @PostMapping
    public ResponseEntity<SubjectResponse> createSubject(
            @RequestBody SubjectRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(subjectService.createSubject(request));
    }

    @GetMapping
    public ResponseEntity<Page<SubjectResponse>> getSubjects(Pageable pageable) {
        return ResponseEntity.ok(subjectService.getSubjects(pageable));
    }
}
