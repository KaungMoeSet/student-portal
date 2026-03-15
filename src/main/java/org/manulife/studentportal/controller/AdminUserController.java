package org.manulife.studentportal.controller;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.annotation.IsAdmin;
import org.manulife.studentportal.dto.user.ResetPasswordResponse;
import org.manulife.studentportal.dto.user.UserSummaryDto;
import org.manulife.studentportal.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/users")
@IsAdmin
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<Page<UserSummaryDto>> listUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PostMapping("/{userId}/session/terminate")
    public ResponseEntity<Object> terminateUserSession(@PathVariable Long userId) {

        userService.terminateUserSession(userId);
        return ResponseEntity.ok("Successfully terminated session");
    }

    @PostMapping("/{userId}/password/reset")
    public ResponseEntity<ResetPasswordResponse> resetUserPassword(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.resetUserPassword(userId));
    }
}
