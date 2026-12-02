package com.cnn.CNN.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class NotificationDto {


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long recipientId;
        private String title;
        private String message;
        private String targetUrl;
        private boolean isRead;
        private LocalDateTime createdAt;
    }

}
