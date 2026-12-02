package com.cnn.CNN.dto;

import com.cnn.CNN.entity.CategoryEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class CategoryDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Long id;
        private String name;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String name;
        private String slug;
        private LocalDateTime createdAt;

        public static Response fromEntity(CategoryEntity category) {
            return Response.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .slug(category.getSlug())
                    .createdAt(category.getCreatedAt())
                    .build();
        }
    }
}