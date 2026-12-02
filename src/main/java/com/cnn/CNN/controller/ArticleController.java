package com.cnn.CNN.controller;


import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.dto.ArticleDto;
import com.cnn.CNN.service.ArticleService;
import com.cnn.CNN.storage.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {


    private final ArticleService articleService;
    private final S3Service s3Service;


    @GetMapping
    public ResponseEntity<ApiResponse<Slice<ArticleDto.Response>>> getPublishedArticles(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // Create a pageable object sorted by newest first
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Slice<ArticleDto.Response> articles = articleService.getPublishedArticles(category, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(200, "Articles retrieved successfully", articles));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<ArticleDto.Response>> getArticleBySlug(@PathVariable String slug) {
        ArticleDto.Response article = articleService.getArticleBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(200, "Article retrieved successfully", article));
    }

    @GetMapping("/preview/{id}")
    @PreAuthorize("hasAnyAuthority('AUTHOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ArticleDto.Response>> previewArticle(
            @PathVariable Long id, Principal principal) {
        ArticleDto.Response article = articleService.previewArticle(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(200, "Article preview retrieved successfully", article));
    }


    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('AUTHOR')")
    public ResponseEntity<ApiResponse<ArticleDto.Response>> createArticle(
            @ModelAttribute ArticleDto.CreateRequest request,
            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
            Principal principal) {
        ArticleDto.Response created = articleService.createArticle(request, coverImage, principal.getName());
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Article submitted for admin approval.", created));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('AUTHOR')")
    public ResponseEntity<ApiResponse<ArticleDto.Response>> updateArticle(
            @PathVariable Long id,
            @ModelAttribute ArticleDto.UpdateRequest request,
            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,
            Principal principal) {
        ArticleDto.Response updated = articleService.updateArticle(id, request, coverImage, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(200, "Article updated successfully", updated));
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('AUTHOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteArticle(@PathVariable Long id, Principal principal) {
        articleService.deleteArticle(id, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(200, "Article deleted successfully", null));
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<ArticleDto.Response>> approveArticle(@PathVariable Long id) {
        ArticleDto.Response published = articleService.approveAndPublishArticle(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Article approved and published to CNN stream.", published));
    }

    @PostMapping(value = "/upload-inline-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('AUTHOR')")
    public ResponseEntity<ApiResponse<?>> uploadInlineImage(
            @RequestParam("file") MultipartFile file,
            Principal principal) {

        String imageUrl = s3Service.uploadArticleImage(file, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(200, "Inline image uploaded successfully", Map.of("url", imageUrl)));
    }


    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<List<ArticleDto.Response>>> getPendingArticles() {

        List<ArticleDto.Response> pendingArticles = articleService.getPendingArticles();
        return ResponseEntity.ok(ApiResponse.success(200, "Pending articles retrieved successfully", pendingArticles));
    }


    @GetMapping("/my-articles")
    @PreAuthorize("hasAnyAuthority('AUTHOR')")
    public ResponseEntity<ApiResponse<List<ArticleDto.Response>>> getMyArticles(Principal principal) {
        List<ArticleDto.Response> myArticles = articleService.getArticlesByAuthor(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(200, "Your articles retrieved successfully", myArticles));
    }

}
