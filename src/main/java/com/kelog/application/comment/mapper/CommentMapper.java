package com.kelog.application.comment.mapper;

import com.kelog.application.comment.dto.result.CommentResult;
import com.kelog.domain.comment.entity.Comment;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CommentMapper {

    public CommentResult toResult(Comment comment) {
        return toResult(comment, false);
    }

    public CommentResult toResult(Comment comment, boolean includeReplies) {
        CommentResult.CommentResultBuilder builder = CommentResult.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .isDeleted(comment.getIsDeleted())
                .likeCount(comment.getLikeCount())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt());

        if (comment.getUser() != null) {
            builder.userId(comment.getUser().getId())
                   .username(comment.getUser().getUsername())
                   .name(comment.getUser().getName())
                   .userAvatar(comment.getUser().getAvatar());
        }

        if (comment.getParent() != null) {
            builder.parentId(comment.getParent().getId());
        }

        if (includeReplies && comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            List<CommentResult> replies = comment.getReplies().stream()
                    .map(reply -> toResult(reply, false))
                    .collect(Collectors.toList());
            builder.replies(replies);
        } else {
            builder.replies(Collections.emptyList());
        }

        return builder.build();
    }
}
