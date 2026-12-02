package com.cnn.CNN.repo;

import com.cnn.CNN.entity.ArticleEntity;
import com.cnn.CNN.enums.ArticleStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


public interface ArticleRepository extends JpaRepository<ArticleEntity, Long> {

    List<ArticleEntity> findByStatus(ArticleStatus status, Sort sort);

    @Query("SELECT a FROM ArticleEntity a WHERE a.status = :status " +
            "AND (:category IS NULL OR LOWER(a.category.name) = LOWER(CAST(:category AS string))) " +
            "AND (:keyword IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')) " +
            "OR LOWER(a.content) LIKE LOWER(CONCAT('%', CAST(:keyword AS string), '%')))")
    Slice<ArticleEntity> searchPublishedArticles(
            @Param("status") ArticleStatus status,
            @Param("category") String category,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    Optional<ArticleEntity> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // Fetch articles by author username OR author email
    @Query("SELECT a FROM ArticleEntity a WHERE a.author.username = :identifier OR a.author.email = :identifier")
    List<ArticleEntity> findByAuthorUsernameOrEmail(@Param("identifier") String identifier, Sort sort);

    long countByStatus(ArticleStatus status);
    long countByCategoryId(Long categoryId);
}
