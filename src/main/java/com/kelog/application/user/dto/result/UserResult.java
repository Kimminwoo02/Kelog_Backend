package com.kelog.application.user.dto.result;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserResult(
        Long id,
        String username,
        String name,
        String email,
        String bio,
        String avatar,
        String githubUrl,
        String twitterUrl,
        String websiteUrl,
        Long followerCount,
        Long followingCount,
        LocalDateTime createdAt
) {}
