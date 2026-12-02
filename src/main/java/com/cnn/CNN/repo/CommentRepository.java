package com.cnn.CNN.repo;

import com.cnn.CNN.entity.CommentEntity;
import com.cnn.CNN.enums.CommentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {
    
    // Fetch only APPROVED comments for public article display, ordered newest first
    List<CommentEntity> findByArticleIdAndStatusOrderByCreatedAtDesc(Long articleId, CommentStatus status);

}