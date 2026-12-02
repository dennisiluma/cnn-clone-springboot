package com.cnn.CNN.controller;


import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.dto.UserDto;
import com.cnn.CNN.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserDto.Response>> getMyProfile(
            Principal principal) {
        return ResponseEntity.ok(ApiResponse.
                success(200, "user profile fetched successfully", userService.getUserAccountProfile(principal.getName())));
    }

    @PostMapping("/profile-picture")
    public ResponseEntity<ApiResponse<?>> uploadProfilePicture(
            @RequestParam("file") MultipartFile file,
            Principal principal) {

        // principal.getName() extracts the logged-in user's username/email from their JWT
        String imageUrl = userService.uploadProfilePicture(principal.getName(), file);

        return ResponseEntity.ok(ApiResponse.success(200, "Profile picture uploaded successfully", imageUrl));
    }


    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<?>> changePassword(
            @Valid @RequestBody UserDto.ChangePasswordRequest request,
            Principal principal) {

        userService.changePassword(principal.getName(), request);

        return ResponseEntity.ok(ApiResponse.success(200, "Password changed successfully", null));
    }


}
