package com.cnn.CNN.controller;


import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.dto.CommentDto;
import com.cnn.CNN.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;


@RestController
@RequestMapping("/api/comments/{articleId}")
@RequiredArgsConstructor
public class CommentController {


    private final CommentService commentService;


    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentDto.Response>>> getComments(@PathVariable Long articleId) {
        List<CommentDto.Response> comments = commentService.getArticleComments(articleId);
        return ResponseEntity.ok(ApiResponse.success(200, "Comments retrieved successfully", comments));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('USER', 'AUTHOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<CommentDto.Response>> addComment(
            @PathVariable Long articleId,
            @RequestBody CommentDto.CreateRequest request,
            Principal principal) {

        CommentDto.Response createdComment = commentService.addComment(articleId, request, principal.getName());
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Comment added successfully", createdComment));
    }


    @DeleteMapping("/{commentId}")
    @PreAuthorize("hasAnyAuthority('USER', 'AUTHOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteComment(
            @PathVariable Long articleId,
            @PathVariable Long commentId,
            Principal principal) {

        commentService.deleteComment(commentId, principal.getName());
        return ResponseEntity.ok(ApiResponse.success(200, "Comment deleted successfully", null));
    }

}
