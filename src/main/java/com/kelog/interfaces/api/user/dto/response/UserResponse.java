package com.kelog.interfaces.api.user.dto.response;

import com.kelog.application.user.dto.result.UserResult;

import java.time.LocalDateTime;

public record UserResponse(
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
) {
    public static UserResponse from(UserResult result) {
        return new UserResponse(
                result.id(),
                result.username(),
                result.name(),
                result.email(),
                result.bio(),
                result.avatar(),
                result.githubUrl(),
                result.twitterUrl(),
                result.websiteUrl(),
                result.followerCount(),
                result.followingCount(),
                result.createdAt()
        );
    }
}
