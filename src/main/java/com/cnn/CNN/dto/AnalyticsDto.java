package com.cnn.CNN.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

public class AnalyticsDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlatformStatsResponse {
        long totalUsers;
        long totalAdmins;
        long totalAuthors;
        long totalRegularUsers;

        long totalArticles;
        long publishedArticles;
        long draftArticles;

        long totalCategories;
        long totalComments;
        long totalSubscribers;

        Map<String, Long> articlesPerCategory;

        double averageNewUsersPerDay;
        double averageNewUsersPerWeek;
        double averageNewUsersPerMonth;
    }
}
