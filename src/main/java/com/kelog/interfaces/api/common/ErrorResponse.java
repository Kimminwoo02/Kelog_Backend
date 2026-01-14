package com.kelog.interfaces.api.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 표준화된 에러 응답 DTO
 *
 * @author Kelog Team
 * @since 1.0.0
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * 에러 발생 시간
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * HTTP 상태 코드
     */
    private int status;

    /**
     * 애플리케이션 에러 코드
     */
    private String code;

    /**
     * 에러 메시지
     */
    private String message;

    /**
     * 요청 경로
     */
    private String path;

    /**
     * Validation 에러 상세 정보
     */
    private List<FieldError> errors;

    /**
     * 디버그 정보 (개발 환경에서만 포함)
     */
    private String debugMessage;

    /**
     * Field Validation 에러 상세 정보
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        private String field;
        private Object rejectedValue;
        private String message;
    }

    /**
     * 단순 에러 응답 생성
     */
    public static ErrorResponse of(int status, String code, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .code(code)
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Validation 에러 응답 생성
     */
    public static ErrorResponse ofValidation(int status, String code, String message, String path,
                                            List<FieldError> errors) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .code(code)
                .message(message)
                .path(path)
                .errors(errors)
                .build();
    }

    /**
     * 디버그 정보 포함 에러 응답 생성
     */
    public static ErrorResponse ofWithDebug(int status, String code, String message, String path,
                                           String debugMessage) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .code(code)
                .message(message)
                .path(path)
                .debugMessage(debugMessage)
                .build();
    }
}
