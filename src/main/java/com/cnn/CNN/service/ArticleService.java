package com.cnn.CNN.service;


import com.cnn.CNN.dto.ArticleDto;
import com.cnn.CNN.entity.*;
import com.cnn.CNN.enums.ArticleStatus;
import com.cnn.CNN.enums.Role;
import com.cnn.CNN.exception.ForbiddenException;
import com.cnn.CNN.exception.ResourceNotFoundException;
import com.cnn.CNN.repo.*;
import com.cnn.CNN.storage.S3Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleService {


    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final SubscriptionRepository subscriptionRepository;
    private final NotificationRepository notificationRepository;
    private final S3Service s3Service;
    private final CategoryRepository categoryRepository;


    @Value("${admin.email}")
    private String adminEmail;

    @Value("${app.admin.approval-url}")
    private String adminApprovalUrl;




    @Transactional
    public ArticleDto.Response createArticle(ArticleDto.CreateRequest request, MultipartFile coverImage, String username) {
        log.info("inside createArticle");

        UserEntity author = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        String generatedSlug = generateUniqueSlug(request.getTitle());
        log.info("article slug is: {}", generatedSlug);

        // Upload cover image to S3 if provided
        String coverImageUrl = null;
        if (coverImage != null && !coverImage.isEmpty()) {
            coverImageUrl = s3Service.uploadArticleImage(coverImage, username);
        }

        // Fetch category by ID
        CategoryEntity category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        ArticleEntity article = ArticleEntity.builder()
                .title(request.getTitle())
                .slug(generatedSlug)
                .content(request.getContent())
                .coverImageUrl(coverImageUrl)
                .status(ArticleStatus.DRAFT)
                .author(author)
                .category(category)
                .build();

        ArticleEntity savedArticle = articleRepository.save(article);

        // Notify admins via email that a new article has been submitted
        notifyAdminsOfSubmissionAsync(savedArticle, author.getUsername());

        return ArticleDto.Response.fromEntity(savedArticle);
    }


    @Transactional
    public ArticleDto.Response updateArticle(Long articleId, ArticleDto.UpdateRequest request, MultipartFile coverImage, String username) {
        ArticleEntity article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + articleId));

        UserEntity currentUser = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isAdmin = currentUser.getRoles().contains(Role.ADMIN);
        boolean isOwner = article.getAuthor().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You are not authorized to edit this article.");
        }

        // Update title ONLY if provided and not blank
        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            article.setTitle(request.getTitle());
        }

        // Update content ONLY if provided and not blank
        if (request.getContent() != null && !request.getContent().isBlank()) {
            article.setContent(request.getContent());
        }

        // Upload and replace cover image ONLY if a new file is attached
        if (coverImage != null && !coverImage.isEmpty()) {
            String newCoverUrl = s3Service.uploadArticleImage(coverImage, username);
            article.setCoverImageUrl(newCoverUrl);
        }

        // Update category ONLY if categoryId is provided
        if (request.getCategoryId() != null) {
            CategoryEntity category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));
            article.setCategory(category);
        }

        return ArticleDto.Response.fromEntity(articleRepository.save(article));
    }



    @Transactional
    public ArticleDto.Response approveAndPublishArticle(Long articleId) {
        ArticleEntity article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + articleId));

        article.setStatus(ArticleStatus.PUBLISHED);
        article.setPublishedAt(LocalDateTime.now());

        ArticleEntity publishedArticle = articleRepository.save(article);

        // Publish in-app notifications to subscribers (NO EMAIL)
        createInAppNotificationsForSubscribers(publishedArticle);

        return ArticleDto.Response.fromEntity(publishedArticle);
    }


    @Transactional
    public void deleteArticle(Long articleId, String username) {
        ArticleEntity article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + articleId));

        UserEntity currentUser = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isAdmin = currentUser.getRoles().contains(Role.ADMIN);
        boolean isOwner = article.getAuthor().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You are not authorized to delete this article.");
        }

        articleRepository.delete(article);
    }


    @Transactional(readOnly = true)
    public List<ArticleDto.Response> getPendingArticles() {
        List<ArticleEntity> pendingEntities = articleRepository.findByStatus(
                ArticleStatus.DRAFT,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return pendingEntities.stream()
                .map(ArticleDto.Response::fromEntity)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public Slice<ArticleDto.Response> getPublishedArticles(String category, String keyword, Pageable pageable) {
        Slice<ArticleEntity> articleSlice = articleRepository.searchPublishedArticles(
                ArticleStatus.PUBLISHED,
                category,
                keyword,
                pageable
        );
        return articleSlice.map(ArticleDto.Response::fromEntity);
    }

    @Transactional(readOnly = true)
    public ArticleDto.Response getArticleBySlug(String slug) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with slug: " + slug));

        if (article.getStatus() != ArticleStatus.PUBLISHED) {
            throw new ResourceNotFoundException("Article is not published yet.");
        }

        return ArticleDto.Response.fromEntity(article);
    }


    @Transactional(readOnly = true)
    public ArticleDto.Response previewArticle(Long articleId, String username) {
        ArticleEntity article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found: " + articleId));

        UserEntity currentUser = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isAdmin = currentUser.getRoles().contains(Role.ADMIN);
        boolean isOwner = article.getAuthor().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You are not authorized to preview this draft article.");
        }

        return ArticleDto.Response.fromEntity(article);
    }




    @Transactional(readOnly = true)
    public List<ArticleDto.Response> getArticlesByAuthor(String username) {

        List<ArticleEntity> articles = articleRepository.findByAuthorUsernameOrEmail(
                username,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return articles.stream()
                .map(ArticleDto.Response::fromEntity)
                .collect(Collectors.toList());
    }

    private void createInAppNotificationsForSubscribers(ArticleEntity article) {
        List<SubscriptionEntity> activeSubscribers = subscriptionRepository.findByActiveTrue();
        for (SubscriptionEntity sub : activeSubscribers) {
            try {
                userRepository.findByUsernameOrEmail(sub.getEmail()).ifPresent(user -> {
                    NotificationEntity notification = NotificationEntity.builder()
                            .recipient(user)
                            .title("Breaking News Published")
                            .message("Check out the newly published story: " + article.getTitle())
                            .targetUrl("/articles/" + article.getSlug())
                            .isRead(false)
                            .build();
                    notificationRepository.save(notification);
                });
            } catch (Exception e) {
                log.error("Failed to create in-app notification for subscriber {}: {}", sub.getEmail(), e.getMessage());
            }
        }
    }

    @Async
    public void notifyAdminsOfSubmissionAsync(ArticleEntity article, String authorName) {
        try {
            Map<String, Object> variables = Map.of(
                    "adminName", "Admin",
                    "authorName", authorName,
                    "articleTitle", article.getTitle(),
                    "approvalUrl", adminApprovalUrl
            );

            emailService.sendHtmlEmail(
                    adminEmail,
                    "New Article Submission Pending Approval: " + article.getTitle(),
                    "article-submitted-admin",
                    variables
            );
            log.info("Submission notification email sent successfully to admin: {}", adminEmail);

        } catch (Exception e) {
            log.error("Failed to send submission email to admin {}: {}", adminEmail, e.getMessage());
        }
    }



    private String generateUniqueSlug(String title) {
        String baseSlug = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-");

        String slug = baseSlug;
        int attempt = 0;

        while (articleRepository.existsBySlug(slug)) {
            String randomSuffix = UUID.randomUUID().toString().substring(0, 4);
            slug = baseSlug + "-" + randomSuffix;
            attempt++;
            if (attempt > 5) {
                slug = baseSlug + "-" + System.currentTimeMillis();
                break;
            }
        }
        return slug;
    }

}
