package com.kelog.application.auth.dto.command;

import lombok.Builder;

@Builder
public record LoginCommand(
        String email,
        String password
) {}
