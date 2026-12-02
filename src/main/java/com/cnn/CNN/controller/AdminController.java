package com.cnn.CNN.controller;


import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.dto.UserDto;
import com.cnn.CNN.enums.Role;
import com.cnn.CNN.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {


    private final UserService userService;


    @PostMapping("/roles")
    public ResponseEntity<ApiResponse<?>> addRoleToUser(
            @RequestParam String identifier,
            @RequestParam Role role) {

        userService.addRoleToUser(identifier, role);
        return ResponseEntity.ok(ApiResponse.success(200, "Role " + role + " successfully added to user: " + identifier, null));
    }

    @DeleteMapping("/roles")
    public ResponseEntity<ApiResponse<?>> removeRoleFromUser(
            @RequestParam String identifier,
            @RequestParam Role role) {

        userService.removeRoleFromUser(identifier, role);
        return ResponseEntity.ok(ApiResponse.success(200, "Role " + role + " successfully removed from user: " + identifier, null));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto.Response>>> getAllUsers(
            @RequestParam(required = false) Role role) {

        List<UserDto.Response> users = userService.getAllUsersByRole(role);
        return ResponseEntity.ok(ApiResponse.success(200, "Users retrieved successfully", users));
    }
}
