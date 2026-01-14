package com.kelog.interfaces.api.comment.dto.response;

import com.kelog.application.comment.dto.result.CommentResult;

import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(
        Long id,
        String content,
        Boolean isDeleted,
        Integer likeCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        UserInfo user,
        Long parentId,
        List<CommentResponse> replies
) {
    public record UserInfo(
            Long id,
            String username,
            String name,
            String avatar
    ) {}

    public static CommentResponse from(CommentResult result) {
        UserInfo user = null;
        if (result.userId() != null) {
            user = new UserInfo(
                    result.userId(),
                    result.username(),
                    result.name(),
                    result.userAvatar()
            );
        }

        List<CommentResponse> replies = null;
        if (result.replies() != null && !result.replies().isEmpty()) {
            replies = result.replies().stream()
                    .map(CommentResponse::from)
                    .toList();
        }

        return new CommentResponse(
                result.id(),
                result.content(),
                result.isDeleted(),
                result.likeCount(),
                result.createdAt(),
                result.updatedAt(),
                user,
                result.parentId(),
                replies
        );
    }
}
