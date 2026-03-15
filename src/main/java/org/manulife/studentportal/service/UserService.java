package org.manulife.studentportal.service;

import org.manulife.studentportal.dto.user.ResetPasswordResponse;
import org.manulife.studentportal.dto.user.UserSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminService {

    Page<UserSummaryDto> getAllUsers(Pageable pageable);

    void terminateUserSession(Long userId);

    ResetPasswordResponse resetUserPassword(Long userId);
}
