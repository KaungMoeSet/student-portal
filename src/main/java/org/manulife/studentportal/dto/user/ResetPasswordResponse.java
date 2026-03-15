package org.manulife.studentportal.dto.user;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResetPasswordResponse {
    private String temporaryPassword;
    private String message;
}
