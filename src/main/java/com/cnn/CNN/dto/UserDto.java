package com.cnn.CNN.dto;

import com.cnn.CNN.entity.UserEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.Set;
import java.util.stream.Collectors;

public class UserDto {

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String username;
        private String email;
        private String profilePictureUrl;
        private String provider;
        private Set<String> roles;


        public static Response fromEntity(UserEntity user) {

            if (user == null) {
                return null;
            }

            return Response.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .profilePictureUrl(user.getProfilePictureUrl())
                    .provider(user.getProvider().name())
                    .roles(user.getRoles().stream()
                            .map(Enum::name)
                            .collect(Collectors.toSet()))
                    .build();

        }
    }


    @Data
    public static class ChangePasswordRequest {
        @NotBlank(message = "Old password is required")
        private String oldPassword;

        @NotBlank(message = "New password is required")
        @Size(min = 3, message = "New password must be at least 3 characters long")
        private String newPassword;
    }

}