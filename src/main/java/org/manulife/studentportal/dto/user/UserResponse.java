package org.manulife.studentportal.dto.user;

import lombok.Builder;

@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String generatedPassword;
}
