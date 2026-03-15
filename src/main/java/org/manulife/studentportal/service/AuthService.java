package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.auth.*;

public interface AuthService {

    LoginResponse authenticate(LoginRequest loginRequest);

    LogoutResponse logout(String tokenHeader);

    ChangePasswordResponse changePassword(ChangePasswordRequest request);
}
