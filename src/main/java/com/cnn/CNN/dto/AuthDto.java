package com.cnn.CNN.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        private String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 3, message = "Password must be at least 3 characters")
        private String password;

        // TEMPORARY: Allow passing a role during dev/testing (comment out or remove later)
        private String role;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Email or username is required")
        private String emailOrUsername;

        @NotBlank(message = "Password is required")
        private String password;
    }
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginResponse {
        private String token;
        private UserDto.Response user;
    }
    @Data
    public static class ForgotPasswordRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        private String email;
    }

    @Data
    public static class ResetPasswordRequest {

        @NotBlank(message = "Reset code is required")
        @Size(min = 5, max = 5, message = "Reset code must be exactly 5 characters")
        private String code;

        @NotBlank(message = "New password is required")
        @Size(min = 3, message = "Password must be at least 3 characters")
        private String newPassword;
    }
}
