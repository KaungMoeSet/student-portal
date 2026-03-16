package org.manulife.studentportal.service.impl;

import org.manulife.studentportal.dto.auth.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.entity.User;
import org.manulife.studentportal.exception.InvalidPasswordResetException;
import org.manulife.studentportal.exception.PasswordResetRequiredException;
import org.manulife.studentportal.repository.UserRepository;
import org.manulife.studentportal.security.CustomUserDetails;
import org.manulife.studentportal.security.JwtTokenProvider;
import org.manulife.studentportal.security.TokenService;
import org.manulife.studentportal.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String PASSWORD_RESET_REQUIRED_MESSAGE = "Password reset is required before logging in.";
    private static final String INVALID_PASSWORD_RESET_MESSAGE = "Invalid password reset request.";

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final TokenService tokenService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public LoginResponse authenticate(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if password reset is required
        if (user.isPasswordResetRequired()) {
            throw new PasswordResetRequiredException(PASSWORD_RESET_REQUIRED_MESSAGE);
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Generate JWT
        String jwt = tokenProvider.generateToken(authentication);
        String jti = tokenProvider.getJtiFromJWT(jwt);

        // Store as active session (overwrites any existing session)
        tokenService.storeActiveSession(user.getId(), jti, tokenProvider.getExpirationMs());

        return new LoginResponse(jwt, "Bearer");
    }

    @Override
    @Transactional
    public LogoutResponse logout(String tokenHeader) {
        if (tokenHeader != null && tokenHeader.startsWith("Bearer ")) {
            String jwt = tokenHeader.substring(7);
            if (tokenProvider.validateToken(jwt)) {
                Long userId = tokenProvider.getUserIdFromJWT(jwt);
                tokenService.removeActiveSession(userId);
            }
        }

        return new LogoutResponse("Logged out successfully");
    }

    @Override
    @Transactional
    public ChangePasswordResponse changePassword(ChangePasswordRequest request) {
        User user = resolvePasswordResetUser(request.getUsername());

        validatePasswordResetState(user, request.getTemporaryPassword());

        // Set new password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetRequired(false);
        user.setTempPasswordExpiry(null);
        userRepository.save(user);

        // Invalidate any existing session (if any)
        tokenService.removeActiveSession(user.getId());
        return new ChangePasswordResponse("Password changed successfully. You can now log in with your new password.");
    }

    private User resolvePasswordResetUser(String requestedUsername) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            User authenticatedUser = userRepository.findById(userDetails.getId())
                    .orElseThrow(() -> new InvalidPasswordResetException(INVALID_PASSWORD_RESET_MESSAGE));

            if (!authenticatedUser.getUsername().equals(requestedUsername)) {
                throw new InvalidPasswordResetException(INVALID_PASSWORD_RESET_MESSAGE);
            }

            return authenticatedUser;
        }

        return userRepository.findByUsername(requestedUsername)
                .orElseThrow(() -> new InvalidPasswordResetException(INVALID_PASSWORD_RESET_MESSAGE));
    }

    private void validatePasswordResetState(User user, String temporaryPassword) {
        if (!user.isPasswordResetRequired() || user.getTempPasswordExpiry() == null) {
            throw new InvalidPasswordResetException(INVALID_PASSWORD_RESET_MESSAGE);
        }

        if (user.getTempPasswordExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidPasswordResetException(INVALID_PASSWORD_RESET_MESSAGE);
        }

        if (!passwordEncoder.matches(temporaryPassword, user.getPassword())) {
            throw new InvalidPasswordResetException(INVALID_PASSWORD_RESET_MESSAGE);
        }
    }
}
