package org.manulife.studentportal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.user.*;
import org.manulife.studentportal.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/users")
@IsAdmin
public class AdminUserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<CreateUserResponse> createAdminUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createAdminUser(request));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UpdateUserResponse> updateAdminUser(@PathVariable Long userId, @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(userId, request));
    }

    @GetMapping
    public ResponseEntity<Page<UserSummaryDto>> listAdminUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PostMapping("/{userId}/session/terminate")
    public ResponseEntity<TerminateSessionResponse> terminateUserSession(@PathVariable Long userId) {

        return ResponseEntity.ok(userService.terminateUserSession(userId));
    }

    @PostMapping("/{userId}/password/reset")
    public ResponseEntity<ResetPasswordResponse> resetUserPassword(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.resetUserPassword(userId));
    }
}
