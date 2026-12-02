package com.cnn.CNN.service;


import com.cnn.CNN.dto.AnalyticsDto;
import com.cnn.CNN.entity.UserEntity;
import com.cnn.CNN.enums.ArticleStatus;
import com.cnn.CNN.enums.Role;
import com.cnn.CNN.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {


    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;
    private final SubscriptionRepository subscriptionRepository;





    @Transactional(readOnly = true)
    public AnalyticsDto.PlatformStatsResponse getPlatformStatistics() {
        List<UserEntity> allUsers = userRepository.findAll();
        long totalUsers = allUsers.size();

        long totalAdmins = allUsers.stream().filter(u -> u.getRoles().contains(Role.ADMIN)).count();
        long totalAuthors = allUsers.stream().filter(u -> u.getRoles().contains(Role.AUTHOR)).count();
        long totalRegularUsers = allUsers.stream().filter(u -> u.getRoles().contains(Role.USER)).count();

        long totalArticles = articleRepository.count();
        long publishedArticles = articleRepository.countByStatus(ArticleStatus.PUBLISHED);
        long draftArticles = articleRepository.countByStatus(ArticleStatus.DRAFT);

        long totalCategories = categoryRepository.count();
        long totalComments = commentRepository.count();
        long totalSubscribers = subscriptionRepository.countByActive(true);

        // Articles per category breakdown
        Map<String, Long> articlesPerCategory = new HashMap<>();
        categoryRepository.findAll().forEach(category -> {
            long count = articleRepository.countByCategoryId(category.getId());
            articlesPerCategory.put(category.getName(), count);
        });

        // Calculate average new users registered per day/week/month based on account age
        double avgDay = 0.0;
        double avgWeek = 0.0;
        double avgMonth = 0.0;

        if (!allUsers.isEmpty()) {
            LocalDateTime oldestUserDate = allUsers.stream()
                    .map(UserEntity::getCreatedAt)
                    .filter(java.util.Objects::nonNull)
                    .min(LocalDateTime::compareTo)
                    .orElse(LocalDateTime.now());

            long daysBetween = Math.max(1, ChronoUnit.DAYS.between(oldestUserDate, LocalDateTime.now()));
            long weeksBetween = Math.max(1, ChronoUnit.WEEKS.between(oldestUserDate, LocalDateTime.now()));
            long monthsBetween = Math.max(1, ChronoUnit.MONTHS.between(oldestUserDate, LocalDateTime.now()));

            avgDay = (double) totalUsers / daysBetween;
            avgWeek = (double) totalUsers / weeksBetween;
            avgMonth = (double) totalUsers / monthsBetween;
        }

        return AnalyticsDto.PlatformStatsResponse.builder()
                .totalUsers(totalUsers)
                .totalAdmins(totalAdmins)
                .totalAuthors(totalAuthors)
                .totalRegularUsers(totalRegularUsers)
                .totalArticles(totalArticles)
                .publishedArticles(publishedArticles)
                .draftArticles(draftArticles)
                .totalCategories(totalCategories)
                .totalComments(totalComments)
                .totalSubscribers(totalSubscribers)
                .articlesPerCategory(articlesPerCategory)
                .averageNewUsersPerDay(Math.round(avgDay * 100.0) / 100.0)
                .averageNewUsersPerWeek(Math.round(avgWeek * 100.0) / 100.0)
                .averageNewUsersPerMonth(Math.round(avgMonth * 100.0) / 100.0)
                .build();
    }


}
