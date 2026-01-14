package com.kelog.application.auth.dto.command;

import lombok.Builder;

@Builder
public record RegisterCommand(
        String username,
        String name,
        String email,
        String password
) {}
