package com.kelog.application.post.dto.command;

import lombok.Builder;

import java.util.List;

@Builder
public record CreatePostCommand(
        String title,
        String content,
        String description,
        String thumbnail,
        Boolean isPublic,
        List<String> tags,
        Long seriesId
) {}
