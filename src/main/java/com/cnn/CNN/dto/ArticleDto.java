package com.cnn.CNN.dto;

import com.cnn.CNN.entity.ArticleEntity;
import com.cnn.CNN.enums.ArticleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class ArticleDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private String title;
        private String content;
        private Long categoryId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String title;
        private String content;
        private Long categoryId;
    }


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String title;
        private String slug;
        private String content;
        private String coverImageUrl;
        private ArticleStatus status;
        private String authorUsername;
        private String authorImageUrl;
        private Long categoryId;
        private String categoryName;
        private LocalDateTime publishedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;


        public static Response fromEntity(ArticleEntity article) {
            return Response.builder()
                    .id(article.getId())
                    .title(article.getTitle())
                    .slug(article.getSlug())
                    .content(article.getContent())
                    .coverImageUrl(article.getCoverImageUrl())
                    .status(article.getStatus())
                    .authorUsername(article.getAuthor() != null ? article.getAuthor().getUsername() : null)
                    .categoryId(article.getCategory() != null ? article.getCategory().getId() : null)
                    .categoryName(article.getCategory() != null ? article.getCategory().getName() : null)
                    .authorImageUrl(article.getAuthor().getProfilePictureUrl() != null ? article.getAuthor().getProfilePictureUrl() : null)
                    .publishedAt(article.getPublishedAt())
                    .createdAt(article.getCreatedAt())
                    .updatedAt(article.getUpdatedAt())
                    .build();
        }
    }
}
