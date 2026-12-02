package com.cnn.CNN.service;


import com.cnn.CNN.dto.CommentDto;
import com.cnn.CNN.entity.ArticleEntity;
import com.cnn.CNN.entity.CommentEntity;
import com.cnn.CNN.entity.UserEntity;
import com.cnn.CNN.enums.CommentStatus;
import com.cnn.CNN.enums.Role;
import com.cnn.CNN.exception.ForbiddenException;
import com.cnn.CNN.exception.ResourceNotFoundException;
import com.cnn.CNN.repo.ArticleRepository;
import com.cnn.CNN.repo.CommentRepository;
import com.cnn.CNN.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {


    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;


    @Transactional
    public CommentDto.Response addComment(Long articleId, CommentDto.CreateRequest request, String username) {
        ArticleEntity article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found with ID: " + articleId));

        UserEntity user = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        CommentEntity comment = CommentEntity.builder()
                .content(request.getContent())
                .article(article)
                .user(user)
                .status(CommentStatus.APPROVED) // Change to CommentStatus.PENDING if you want admin moderation first
                .build();

        CommentEntity savedComment = commentRepository.save(comment);
        return CommentDto.Response.fromEntity(savedComment);
    }


    @Transactional(readOnly = true)
    public List<CommentDto.Response> getArticleComments(Long articleId) {
        // Ensure article exists
        if (!articleRepository.existsById(articleId)) {
            throw new ResourceNotFoundException("Article not found with ID: " + articleId);
        }

        return commentRepository.findByArticleIdAndStatusOrderByCreatedAtDesc(articleId, CommentStatus.APPROVED)
                .stream()
                .map(CommentDto.Response::fromEntity)
                .collect(Collectors.toList());
    }


    @Transactional
    public void deleteComment(Long commentId, String username) {
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with ID: " + commentId));

        UserEntity currentUser = userRepository.findByUsernameOrEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        boolean isAdmin = currentUser.getRoles().contains(Role.ADMIN);
        boolean isOwner = comment.getUser().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You are not authorized to delete this comment.");
        }

        commentRepository.delete(comment);
    }




}
