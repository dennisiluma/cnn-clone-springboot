package com.cnn.CNN.service;


import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.dto.AuthDto;
import com.cnn.CNN.dto.UserDto;
import com.cnn.CNN.entity.PasswordResetTokenEntity;
import com.cnn.CNN.entity.UserEntity;
import com.cnn.CNN.enums.AuthProvider;
import com.cnn.CNN.enums.Role;
import com.cnn.CNN.exception.BadRequestException;
import com.cnn.CNN.repo.PasswordResetTokenRepository;
import com.cnn.CNN.repo.UserRepository;
import com.cnn.CNN.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;


    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private static final String ALPHA_CAPS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";


    @Value("${frontend.url}")
    private String frontendUrl;



    @Transactional
    public ApiResponse<UserDto.Response> registerUser(AuthDto.RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already taken!");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken!");
        }

        // Determine role from request body (Defaults to USER if null or blank)
        Role assignedRole = Role.USER;
        if (request.getRole() != null && !request.getRole().isBlank()) {
            try {
                assignedRole = Role.valueOf(request.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid role provided. Allowed roles: USER, AUTHOR, ADMIN");
            }
        }
        UserEntity user = UserEntity.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .provider(AuthProvider.LOCAL)
                .roles(Set.of(assignedRole))
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        UserEntity savedUser = userRepository.save(user);

        // Send Welcome Email
        try {
            Map<String, Object> variables = Map.of(
                    "username", savedUser.getUsername(),
                    "portalUrl", frontendUrl
            );
            emailService.sendHtmlEmail(
                    savedUser.getEmail(),
                    "Welcome to News Portal!",
                    "welcome",
                    variables
            );
        } catch (Exception e) {
            log.error("Failed to send welcome email: {}", e.getMessage());
        }

        UserDto.Response userResponse = UserDto.Response.fromEntity(savedUser);

        return ApiResponse.success(
                HttpStatus.CREATED.value(),
                "User registered successfully. Welcome email sent!",
                userResponse
        );
    }



    public ApiResponse<AuthDto.LoginResponse> loginUser(AuthDto.LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmailOrUsername(), request.getPassword())
        );

        String token = tokenProvider.generateToken(authentication);

        UserEntity user = userRepository.findByUsernameOrEmail(request.getEmailOrUsername())
                .or(() -> userRepository.findByUsernameOrEmail(request.getEmailOrUsername()))
                .orElseThrow(() -> new BadRequestException("User not found"));

        UserDto.Response userDto = UserDto.Response.fromEntity(user);

        AuthDto.LoginResponse authData = AuthDto.LoginResponse.builder()
                .token(token)
                .user(userDto)
                .build();

        return ApiResponse.success(
                HttpStatus.OK.value(),
                "Login successful",
                authData
        );
    }



    public ApiResponse<?> forgotPassword(AuthDto.ForgotPasswordRequest request) {
        UserEntity user = userRepository.findByUsernameOrEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User with this email does not exist"));

        // Generate 5-digit ALL CAPS alphanumeric code
        String code = generateUppercaseAlphaNumericCode();
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(60); // 60 mins expiry

        // Remove any existing token for this email first
        passwordResetTokenRepository.findByEmail(request.getEmail()).ifPresent(passwordResetTokenRepository::delete);

        PasswordResetTokenEntity tokenEntity = PasswordResetTokenEntity.builder()
                .email(user.getEmail())
                .code(code)
                .expiryDate(expiryDate)
                .build();

        passwordResetTokenRepository.save(tokenEntity);

        // Construct reset URL for frontend containing ONLY the secure code
        String resetUrl = frontendUrl + "/reset-password?code=" + code;

        try {
            Map<String, Object> variables = Map.of(
                    "username", user.getUsername(),
                    "code", code,
                    "resetUrl", resetUrl
            );
            emailService.sendHtmlEmail(
                    user.getEmail(),
                    "Password Reset Request",
                    "forgot-password",
                    variables
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to send password reset email: " + e.getMessage());
        }

        return ApiResponse.success(HttpStatus.OK.value(), "Password reset code sent to your email", null);
    }



    @Transactional
    public ApiResponse<?> resetPassword(AuthDto.ResetPasswordRequest request) {
        // Find the token entity using the secure 5-digit code
        PasswordResetTokenEntity tokenEntity = passwordResetTokenRepository.findByCode(request.getCode().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset code"));

        // Check if the token has expired
        if (tokenEntity.getExpiryDate().isBefore(LocalDateTime.now())) {
            passwordResetTokenRepository.delete(tokenEntity);
            throw new BadRequestException("Reset code has expired");
        }

        // Pull the genuine email securely from the token record (ignoring any user-supplied URL tampering)
        String userEmail = tokenEntity.getEmail();

        UserEntity user = userRepository.findByUsernameOrEmail(userEmail)
                .orElseThrow(() -> new BadRequestException("Associated user not found"));

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Delete token immediately after successful use
        passwordResetTokenRepository.delete(tokenEntity);

        // Send success notification email
        try {
            Map<String, Object> variables = Map.of(
                    "username", user.getUsername(),
                    "portalUrl", frontendUrl
            );
            emailService.sendHtmlEmail(
                    user.getEmail(),
                    "Password Successfully Updated",
                    "password-reset",
                    variables
            );
        } catch (Exception e) {
            log.error("Failed to send password reset success email: {}", e.getMessage());
        }

        return ApiResponse.success(HttpStatus.OK.value(), "Password has been successfully reset", null);
    }


    private String generateUppercaseAlphaNumericCode() {
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 5; i++) {
            sb.append(ALPHA_CAPS.charAt(secureRandom.nextInt(ALPHA_CAPS.length())));
        }
        return sb.toString();
    }

}
