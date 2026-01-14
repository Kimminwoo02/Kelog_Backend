package com.kelog.application.comment.dto.command;

import lombok.Builder;

@Builder
public record CreateCommentCommand(
        Long postId,
        String content,
        Long parentId
) {}
