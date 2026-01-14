package com.kelog.interfaces.api.auth.dto.request;

import com.kelog.global.util.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "회원가입 요청")
public record RegisterRequest(
        @Schema(description = "사용자명 (영문, 숫자, 언더스코어, 하이픈만 가능)", example = "johndoe", required = true)
        @NotBlank(message = Constants.ValidationMessages.USERNAME_REQUIRED)
        @Size(min = Constants.Defaults.MIN_USERNAME_LENGTH, max = Constants.Defaults.MAX_USERNAME_LENGTH,
              message = Constants.ValidationMessages.USERNAME_SIZE)
        @Pattern(regexp = Constants.Regex.USERNAME, message = "사용자명은 영문, 숫자, 언더스코어, 하이픈만 사용 가능합니다")
        String username,

        @Schema(description = "이름", example = "홍길동", required = true)
        @NotBlank(message = Constants.ValidationMessages.NAME_REQUIRED)
        @Size(min = 2, max = 50, message = "이름은 2-50자여야 합니다")
        String name,

        @Schema(description = "이메일 주소", example = "john@example.com", required = true)
        @NotBlank(message = Constants.ValidationMessages.EMAIL_REQUIRED)
        @Email(message = Constants.ValidationMessages.EMAIL_INVALID)
        String email,

        @Schema(description = "비밀번호 (8-50자)", example = "password123", required = true)
        @NotBlank(message = Constants.ValidationMessages.PASSWORD_REQUIRED)
        @Size(min = Constants.Defaults.MIN_PASSWORD_LENGTH, max = Constants.Defaults.MAX_PASSWORD_LENGTH,
              message = Constants.ValidationMessages.PASSWORD_SIZE)
        String password
) {}
