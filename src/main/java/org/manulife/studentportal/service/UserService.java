package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.user.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    CreateUserResponse createAdminUser(CreateUserRequest request);

    void deleteUser(Long userId);

    UpdateUserResponse updateUser(Long userId, UpdateUserRequest request);

    Page<UserSummaryDto> getAllUsers(Pageable pageable);

    TerminateSessionResponse terminateUserSession(Long userId);

    ResetPasswordResponse resetUserPassword(Long userId);
}
