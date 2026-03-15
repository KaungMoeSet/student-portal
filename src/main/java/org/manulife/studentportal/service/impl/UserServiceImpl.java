package org.manulife.studentportal.service.impl;

import org.manulife.studentportal.dto.user.*;
import org.manulife.studentportal.enums.Role;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.entity.User;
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

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public CreateUserResponse createUser(CreateUserRequest request) {
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ADMIN);

        userRepository.save(user);
        return new CreateUserResponse("User successfully created.");
    }

    @Override
    @Transactional
    public UpdateUserResponse updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setUsername(request.username());
        userRepository.save(user);
        return new UpdateUserResponse("Username successfully updated.");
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
        return userRepository.findAll(pageable)
                .map(this::mapToDto);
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

    private UserSummaryDto mapToDto(User user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .lastLogin(user.getLastLogin())
                .active(tokenService.hasActiveSession(user.getId()))
                .build();
    }
}
