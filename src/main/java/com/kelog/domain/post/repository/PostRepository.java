package com.kelog.domain.post.repository;

import com.kelog.domain.post.entity.Post;
import com.kelog.domain.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Optional<Post> findBySlug(String slug);

    Boolean existsBySlug(String slug);

    Page<Post> findByIsPublicTrueOrderByCreatedAtDesc(Pageable pageable);

    Page<Post> findByAuthorAndIsPublicTrue(User author, Pageable pageable);

    Page<Post> findByAuthor(User author, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.isPublic = true AND LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Post> searchByTitle(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT DISTINCT p FROM Post p JOIN p.postTags pt JOIN pt.tag t WHERE t.name = :tagName AND p.isPublic = true")
    Page<Post> findByTagName(@Param("tagName") String tagName, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.isPublic = true AND p.createdAt >= :startDate ORDER BY SIZE(p.likes) DESC")
    Page<Post> findTrendingPosts(@Param("startDate") LocalDateTime startDate, Pageable pageable);

    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.author LEFT JOIN FETCH p.postTags pt LEFT JOIN FETCH pt.tag WHERE p.id = :id")
    Optional<Post> findByIdWithAuthorAndTags(@Param("id") Long id);

    @Query("SELECT p FROM Post p WHERE p.series.id = :seriesId ORDER BY p.createdAt ASC")
    List<Post> findBySeriesId(@Param("seriesId") Long seriesId);
}
