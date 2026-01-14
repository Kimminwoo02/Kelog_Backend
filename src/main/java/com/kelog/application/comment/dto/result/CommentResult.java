package com.kelog.application.comment.dto.result;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record CommentResult(
        Long id,
        String content,
        Boolean isDeleted,
        Integer likeCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        // User info
        Long userId,
        String username,
        String name,
        String userAvatar,
        // Parent info
        Long parentId,
        // Replies
        List<CommentResult> replies
) {}
