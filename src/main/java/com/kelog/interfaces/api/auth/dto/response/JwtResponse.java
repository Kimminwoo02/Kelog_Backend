package com.kelog.interfaces.api.auth.dto.response;

import com.kelog.application.auth.dto.result.AuthResult;

public record JwtResponse(
        Long userId,
        String username,
        String name,
        String email,
        String accessToken,
        String refreshToken,
        String tokenType
) {
    public static JwtResponse from(AuthResult result) {
        return new JwtResponse(
                result.userId(),
                result.username(),
                result.name(),
                result.email(),
                result.accessToken(),
                result.refreshToken(),
                "Bearer"
        );
    }
}
