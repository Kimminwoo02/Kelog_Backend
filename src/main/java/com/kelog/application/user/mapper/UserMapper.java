package com.kelog.application.user.mapper;

import com.kelog.application.user.dto.result.UserResult;
import com.kelog.domain.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResult toResult(User user) {
        return UserResult.builder()
                .id(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .email(user.getEmail())
                .bio(user.getBio())
                .avatar(user.getAvatar())
                .githubUrl(user.getGithubUrl())
                .twitterUrl(user.getTwitterUrl())
                .websiteUrl(user.getWebsiteUrl())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public UserResult toResult(User user, Long followerCount, Long followingCount) {
        return UserResult.builder()
                .id(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .email(user.getEmail())
                .bio(user.getBio())
                .avatar(user.getAvatar())
                .githubUrl(user.getGithubUrl())
                .twitterUrl(user.getTwitterUrl())
                .websiteUrl(user.getWebsiteUrl())
                .followerCount(followerCount)
                .followingCount(followingCount)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
