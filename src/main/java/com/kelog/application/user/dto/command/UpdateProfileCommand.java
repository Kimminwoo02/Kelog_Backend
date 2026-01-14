package com.kelog.application.user.dto.command;

import lombok.Builder;

@Builder
public record UpdateProfileCommand(
        String name,
        String bio,
        String avatar,
        String githubUrl,
        String twitterUrl,
        String websiteUrl
) {}
