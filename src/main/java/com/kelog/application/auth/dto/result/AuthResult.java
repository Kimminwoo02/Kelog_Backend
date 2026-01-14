package com.kelog.application.auth.dto.result;

import lombok.Builder;

@Builder
public record AuthResult(
        Long userId,
        String username,
        String name,
        String email,
        String accessToken,
        String refreshToken
) {}
