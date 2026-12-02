package com.cnn.CNN.service;


import com.cnn.CNN.dto.UserDto;
import com.cnn.CNN.entity.UserEntity;
import com.cnn.CNN.enums.Role;
import com.cnn.CNN.exception.BadRequestException;
import com.cnn.CNN.exception.ResourceNotFoundException;
import com.cnn.CNN.repo.UserRepository;
import com.cnn.CNN.storage.S3Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final S3Service s3Service;
    private final PasswordEncoder passwordEncoder;


    public UserDto.Response getUserAccountProfile(String email) {

        UserEntity user = userRepository.findByUsernameOrEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        return UserDto.Response.fromEntity(user);
    }


    @Transactional
    public String uploadProfilePicture(String username, MultipartFile file) {

        log.info("Username is:  {}", username);
        UserEntity user = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        // Upload to S3 and get URL
        String fileUrl = s3Service.uploadProfilePicture(file, username);

        user.setProfilePictureUrl(fileUrl);
        userRepository.save(user);

        return fileUrl;
    }


    @Transactional
    public void changePassword(String principalName, UserDto.ChangePasswordRequest request) {
        UserEntity user = userRepository.findByUsernameOrEmail(principalName)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + principalName));

        // Safeguard: Check if user registered via OAuth (password is null)
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BadRequestException("Password updates are not available for accounts created via social/OAuth login.");
        }

        // Verify the old password matches
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Incorrect old password.");
        }

        // Encode and set the new password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password successfully changed for user: {}", user.getUsername());
    }



//    ADMIN METHODS
    @Transactional
    public void addRoleToUser(String identifier, Role role) {
        UserEntity user = userRepository.findByUsernameOrEmail(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + identifier));

        user.getRoles().add(role);
        userRepository.save(user);
    }

    @Transactional
    public void removeRoleFromUser(String identifier, Role role) {
        UserEntity user = userRepository.findByUsernameOrEmail(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + identifier));

        // Prevent accidental removal if it's their last role or safeguard USER role
        if (role == Role.USER && user.getRoles().size() == 1) {
            throw new IllegalStateException("Cannot remove the base USER role.");
        }

        user.getRoles().remove(role);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserDto.Response> getAllUsersByRole(Role role) {
        List<UserEntity> users = userRepository.findAllByRoleOptional(role);
        return users.stream()
                .map(UserDto.Response::fromEntity)
                .collect(Collectors.toList());
    }

}









