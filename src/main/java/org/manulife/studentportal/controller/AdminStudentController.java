package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.student.CreateStudentRequest;
import org.manulife.studentportal.dto.student.StudentAdminDetailResponse;
import org.manulife.studentportal.dto.student.StudentResponse;
import org.manulife.studentportal.dto.student.UpdateStudentRequest;
import org.manulife.studentportal.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/students")
@IsAdmin
public class AdminStudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(request));
    }

    @GetMapping
    public ResponseEntity<Page<StudentResponse>> getAllStudents(Pageable pageable) {

        return ResponseEntity.ok(studentService.getAllStudents(pageable));
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<StudentAdminDetailResponse> getStudentDetail(@PathVariable Long studentId) {

        return ResponseEntity.ok(studentService.getStudentById(studentId));
    }

    @PutMapping("/{studentId}")
    public ResponseEntity<StudentResponse> updateStudent(@PathVariable Long studentId, @Valid @RequestBody UpdateStudentRequest request) {

        return ResponseEntity.ok(studentService.updateStudent(studentId, request));
    }

    @DeleteMapping("/{studentId}")
    public ResponseEntity<Object> deleteStudent(@PathVariable Long studentId) {

        studentService.deleteStudent(studentId);
        return ResponseEntity.ok("Student deleted successfully");
    }

    @PutMapping("/{studentId}/classroom/{classroomId}")
    public ResponseEntity<StudentResponse> assignClassroom(@PathVariable Long studentId, @PathVariable Long classroomId) {

        StudentResponse studentResponse = studentService.assignClassroom(studentId, classroomId);
        return ResponseEntity.ok(studentResponse);
    }

    @DeleteMapping("/{studentId}/classroom")
    public ResponseEntity<Object> removeClassroom(@PathVariable Long studentId) {

        studentService.removeClassroom(studentId);
        return ResponseEntity.ok("Student removed from classroom successfully");
    }
}
