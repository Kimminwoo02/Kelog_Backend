package com.kelog.application.post.dto.result;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record PostResult(
        Long id,
        String title,
        String slug,
        String content,
        String description,
        String thumbnail,
        Integer viewCount,
        Boolean isPublic,
        Integer likeCount,
        Integer commentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        // Author info
        Long authorId,
        String authorUsername,
        String authorName,
        String authorAvatar,
        // Tags
        List<String> tags,
        // Series
        Long seriesId,
        String seriesTitle
) {}
