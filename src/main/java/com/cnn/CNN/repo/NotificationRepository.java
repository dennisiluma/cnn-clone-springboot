package com.cnn.CNN.repo;

import com.cnn.CNN.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {

    // Fetch all notifications for a user, sorted newest first (for the notification bell dropdown)
    List<NotificationEntity> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);

    // Count unread notifications for badge display counters (e.g., "3")
    long countByRecipientIdAndIsReadFalse(Long recipientId);


}
