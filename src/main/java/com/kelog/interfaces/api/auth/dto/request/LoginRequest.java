package com.kelog.interfaces.api.auth.dto.request;

import com.kelog.global.util.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "로그인 요청")
public record LoginRequest(
        @Schema(description = "이메일 주소", example = "john@example.com", required = true)
        @NotBlank(message = Constants.ValidationMessages.EMAIL_REQUIRED)
        @Email(message = Constants.ValidationMessages.EMAIL_INVALID)
        String email,

        @Schema(description = "비밀번호", example = "password123", required = true)
        @NotBlank(message = Constants.ValidationMessages.PASSWORD_REQUIRED)
        String password
) {}
