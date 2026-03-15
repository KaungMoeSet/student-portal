package org.manulife.studentportal.dto.user;

import lombok.Builder;
import lombok.Data;
import org.manulife.studentportal.enums.Role;

import java.time.LocalDateTime;

@Data
@Builder
public class UserSummaryDto {
    private Long id;
    private String username;
    private Role role;
    private LocalDateTime lastLogin;
    private boolean active; // true if user has an active session
}
