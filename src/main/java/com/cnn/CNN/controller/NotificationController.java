package com.cnn.CNN.controller;


import com.cnn.CNN.dto.NotificationDto;
import com.cnn.CNN.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {


    private final NotificationService notificationService;


    @GetMapping
    public ResponseEntity<List<NotificationDto.Response>> getUserNotifications(Principal principal) {
        String username = principal != null ? principal.getName() : null;

        return ResponseEntity.ok(notificationService.getUserNotifications(username));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(Principal principal) {
        String username = principal != null ? principal.getName() : null;

        return ResponseEntity.ok(notificationService.getUnreadCount(username));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, Principal principal) {
        String username = principal != null ? principal.getName() : null;

        notificationService.markAsRead(id, username);
        return ResponseEntity.ok().build();
    }

}
