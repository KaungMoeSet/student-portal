package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.classroom.ClassroomDetailResponse;
import org.manulife.studentportal.dto.classroom.ClassroomRequest;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.service.ClassroomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/classrooms")
@IsAdmin
@RequiredArgsConstructor
public class AdminClassroomController {

    private final ClassroomService classroomService;

    @PostMapping
    public ResponseEntity<ClassroomResponse> createClassroom(@Valid @RequestBody ClassroomRequest request) {
        ClassroomResponse response = classroomService.createClassroom(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<ClassroomResponse>> getAllClassrooms(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(classroomService.getAllClassrooms(pageable));
    }

    @GetMapping("/{classroomId}")
    public ResponseEntity<ClassroomDetailResponse> getClassroomDetail(@PathVariable Long classroomId) {
        return ResponseEntity.ok(classroomService.getClassroomDetail(classroomId));
    }

    @PutMapping("/{classroomId}")
    public ResponseEntity<ClassroomResponse> updateClassroom(@PathVariable Long classroomId, @Valid @RequestBody ClassroomRequest request) {
        ClassroomResponse response = classroomService.updateClassroom(classroomId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{classroomId}")
    public ResponseEntity<Void> deleteClassroom(@PathVariable Long classroomId) {
        classroomService.deleteClassroom(classroomId);
        return ResponseEntity.noContent().build();
    }
}
