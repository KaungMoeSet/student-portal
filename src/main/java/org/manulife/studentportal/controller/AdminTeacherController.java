package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.teacher.*;
import org.manulife.studentportal.service.ClassSubjectService;
import org.manulife.studentportal.service.TeacherService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/teachers")
@IsAdmin
@RequiredArgsConstructor
public class AdminTeacherController {

    private final TeacherService teacherService;
    private final ClassSubjectService classSubjectService;

    @GetMapping
    public ResponseEntity<Page<TeacherResponse>> getAllTeachers(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(teacherService.getAllTeachers(pageable));
    }

    @GetMapping("/{teacherId}")
    public ResponseEntity<TeacherResponse> getTeacherDetail(@PathVariable Long teacherId) {
        return ResponseEntity.ok(teacherService.getTeacherDetail(teacherId));
    }

    @PostMapping
    public ResponseEntity<CreateTeacherResponse> createTeacher(@Valid @RequestBody TeacherRequest request) {
        CreateTeacherResponse response = teacherService.createTeacher(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{teacherId}")
    public ResponseEntity<TeacherResponse> updateTeacher(@PathVariable Long teacherId, @Valid @RequestBody TeacherRequest request) {
        TeacherResponse response = teacherService.updateTeacher(teacherId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{teacherId}")
    public ResponseEntity<Object> deleteTeacher(@PathVariable Long teacherId) {
        teacherService.deleteTeacher(teacherId);
        return ResponseEntity.ok("Successfully deleted teacher");
    }

    @PutMapping("/class-subjects")
    public ResponseEntity<ClassSubjectResponse> assignTeacher(@RequestBody AssignTeacherRequest request) {
        ClassSubjectResponse assignedClassSubject = classSubjectService.createAssignment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignedClassSubject);
    }

    @DeleteMapping("/class-subjects/{classSubjId}")
    public ResponseEntity<Object> unassignTeacher(@PathVariable Long classSubjId ) {
        classSubjectService.deleteAssignment(classSubjId);
        return ResponseEntity.ok("Successfully unassigned teacher");
    }

}
