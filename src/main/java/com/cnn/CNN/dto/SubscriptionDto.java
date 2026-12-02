package com.cnn.CNN.dto;

import com.cnn.CNN.entity.SubscriptionEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

public class SubscriptionDto {

    @Data
    public static class SubscribeRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;
    }

    @Data
    public static class Response {
        private Long id;
        private String email;
        private boolean active;
        private LocalDateTime createdAt;

        public static Response fromEntity(SubscriptionEntity subscription) {
            Response res = new Response();
            res.setId(subscription.getId());
            res.setEmail(subscription.getEmail());
            res.setActive(subscription.isActive());
            res.setCreatedAt(subscription.getCreatedAt());
            return res;
        }
    }
}
