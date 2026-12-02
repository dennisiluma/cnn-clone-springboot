package com.cnn.CNN.service;


import com.cnn.CNN.dto.NotificationDto;
import com.cnn.CNN.dto.UserDto;
import com.cnn.CNN.entity.NotificationEntity;
import com.cnn.CNN.repo.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {


    private final NotificationRepository notificationRepository;
    private final UserService userService;



    @Transactional(readOnly = true)
    public List<NotificationDto.Response> getUserNotifications(String usernameOrEmail) {

        UserDto.Response user = userService.getUserAccountProfile(usernameOrEmail);

        List<NotificationEntity> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(user.getId());

        return notifications.stream().map(n ->
                NotificationDto.Response.builder()
                        .id(n.getId())
                        .recipientId(user.getId())
                        .title(n.getTitle())
                        .message(n.getMessage())
                        .targetUrl(n.getTargetUrl())
                        .isRead(n.isRead())
                        .createdAt(n.getCreatedAt())
                        .build()
        ).collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public long getUnreadCount(String usernameOrEmail) {
        UserDto.Response user = userService.getUserAccountProfile(usernameOrEmail);
        return notificationRepository.countByRecipientIdAndIsReadFalse(user.getId());
    }

    @Transactional
    public void markAsRead(Long id, String usernameOrEmail) {
        // Ensure user is authenticated
        userService.getUserAccountProfile(usernameOrEmail);

        NotificationEntity notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setRead(true);
        notificationRepository.save(notification);
    }

}
