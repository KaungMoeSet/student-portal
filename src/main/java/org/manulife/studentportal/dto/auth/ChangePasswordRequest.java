package org.manulife.studentportal.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank
    private String username;
    @NotBlank
    private String temporaryPassword;
    @NotBlank
    private String newPassword;
}
