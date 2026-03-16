package org.manulife.studentportal.service.impl;

import org.manulife.studentportal.dto.user.*;
import org.manulife.studentportal.enums.Role;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.entity.User;
import org.manulife.studentportal.exception.BusinessConflictException;
import org.manulife.studentportal.exception.ResourceNotFoundException;
import org.manulife.studentportal.repository.UserRepository;
import org.manulife.studentportal.security.TokenService;
import org.manulife.studentportal.service.UserService;
import org.manulife.studentportal.utils.RandomPasswordGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public CreateUserResponse createAdminUser(CreateUserRequest request) {
        validateUsernameAvailable(request.username());
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ADMIN);

        userRepository.save(user);
        return new CreateUserResponse("Admin user successfully created.");
    }

    @Override
    @Transactional
    public UpdateUserResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateUsernameAvailable(request.username(), userId);
        user.setUsername(request.username());
        userRepository.save(user);
        return new UpdateUserResponse("Admin username successfully updated.");
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserSummaryDto> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        Set<Long> activeUserIds = tokenService.findUsersWithActiveSessions(
                users.stream().map(User::getId).toList()
        );

        return users.map(user -> mapToDto(user, activeUserIds.contains(user.getId())));
    }

    @Override
    @Transactional
    public TerminateSessionResponse terminateUserSession(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        tokenService.removeActiveSession(userId);
        return new TerminateSessionResponse("User session terminated successfully");
    }

    @Override
    @Transactional
    public ResetPasswordResponse resetUserPassword(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        String tempPassword = RandomPasswordGenerator.generateRandomPassword(8);

        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setPasswordResetRequired(true);
        user.setTempPasswordExpiry(LocalDateTime.now().plusDays(1));

        tokenService.removeActiveSession(userId);
        userRepository.save(user);

        return new ResetPasswordResponse(tempPassword, "Temporary password set. User must change it within 24 hours.");
    }

    private UserSummaryDto mapToDto(User user, boolean active) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .lastLogin(user.getLastLogin())
                .active(active)
                .build();
    }

    private void validateUsernameAvailable(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessConflictException("Username already exists");
        }
    }

    private void validateUsernameAvailable(String username, Long currentUserId) {
        if (userRepository.existsByUsernameAndIdNot(username, currentUserId)) {
            throw new BusinessConflictException("Username already exists");
        }
    }
}
