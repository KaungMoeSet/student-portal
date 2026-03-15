package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.classroom.ClassroomRequest;
import org.manulife.studentportal.dto.classroom.ClassroomResponse;
import org.manulife.studentportal.service.ClassroomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/classes")
@IsAdmin
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classService;

    @GetMapping
    public ResponseEntity<Page<ClassroomResponse>> getAllClasses(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(classService.getAllClassrooms(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassroomResponse> getClassById(@PathVariable Long id) {
        return ResponseEntity.ok(classService.getClassroomById(id));
    }

    @PostMapping
    public ResponseEntity<ClassroomResponse> createClass(@Valid @RequestBody ClassroomRequest request) {
        ClassroomResponse response = classService.createClass(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassroomResponse> updateClass(@PathVariable Long id, @Valid @RequestBody ClassroomRequest request) {
        ClassroomResponse response = classService.updateClass(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteClass(@PathVariable Long id) {
        classService.deleteClass(id);
        return ResponseEntity.ok("Successfully deleted class");
    }
}
