package com.cnn.CNN.dto;


import com.cnn.CNN.entity.CommentEntity;
import lombok.Data;

import java.time.LocalDateTime;

public class CommentDto {

    @Data
    public static class CreateRequest {
        private String content;
    }

    @Data
    public static class Response {
        private Long id;
        private String content;
        private String username;
        private String userProfilePictureUrl;
        private LocalDateTime createdAt;

        public static Response fromEntity(CommentEntity comment) {
            Response res = new Response();
            res.setId(comment.getId());
            res.setContent(comment.getContent());
            res.setUsername(comment.getUser() != null ? comment.getUser().getUsername() : "Anonymous");
            res.setUserProfilePictureUrl(comment.getUser() != null ? comment.getUser().getProfilePictureUrl() : null);
            res.setCreatedAt(comment.getCreatedAt());
            return res;
        }
    }
}