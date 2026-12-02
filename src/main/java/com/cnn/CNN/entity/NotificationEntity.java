package com.cnn.CNN.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "notifications")
@Entity
public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity recipient;

    @Column(nullable = false)
    private String title; // e.g., "Breaking News"

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message; // The core message body

    @Column(name = "target_url")
    private String targetUrl; // e.g., "/articles/breaking-news-slug" for deep-linking

    @Column(name = "is_read", nullable = false)
    private boolean isRead = false; // For the React in-app notification bell

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
