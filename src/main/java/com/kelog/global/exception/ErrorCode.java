package com.kelog.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 애플리케이션 에러 코드 정의
 *
 * @author Kelog Team
 * @since 1.0.0
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Authentication & Authorization (1xxx)
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH-1001", "인증이 필요합니다"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH-1002", "권한이 없습니다"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "AUTH-1003", "이메일 또는 비밀번호가 올바르지 않습니다"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH-1004", "토큰이 만료되었습니다"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH-1005", "유효하지 않은 토큰입니다"),
    REFRESH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH-1006", "리프레시 토큰이 만료되었습니다"),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH-1007", "유효하지 않은 리프레시 토큰입니다"),

    // Resource Not Found (2xxx)
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "RES-2001", "사용자를 찾을 수 없습니다"),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "RES-2002", "게시글을 찾을 수 없습니다"),
    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "RES-2003", "댓글을 찾을 수 없습니다"),
    TAG_NOT_FOUND(HttpStatus.NOT_FOUND, "RES-2004", "태그를 찾을 수 없습니다"),
    SERIES_NOT_FOUND(HttpStatus.NOT_FOUND, "RES-2005", "시리즈를 찾을 수 없습니다"),
    FILE_NOT_FOUND(HttpStatus.NOT_FOUND, "RES-2006", "파일을 찾을 수 없습니다"),

    // Duplicate Resource (3xxx)
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "DUP-3001", "이미 사용 중인 이메일입니다"),
    DUPLICATE_USERNAME(HttpStatus.CONFLICT, "DUP-3002", "이미 사용 중인 사용자명입니다"),
    DUPLICATE_SLUG(HttpStatus.CONFLICT, "DUP-3003", "이미 사용 중인 URL입니다"),
    ALREADY_LIKED(HttpStatus.CONFLICT, "DUP-3004", "이미 좋아요를 눌렀습니다"),
    ALREADY_FOLLOWING(HttpStatus.CONFLICT, "DUP-3005", "이미 팔로우 중입니다"),

    // Validation Error (4xxx)
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "VAL-4001", "입력값이 올바르지 않습니다"),
    INVALID_EMAIL_FORMAT(HttpStatus.BAD_REQUEST, "VAL-4002", "올바른 이메일 형식이 아닙니다"),
    INVALID_USERNAME_FORMAT(HttpStatus.BAD_REQUEST, "VAL-4003", "사용자명은 3-20자의 영문, 숫자, 언더스코어, 하이픈만 사용 가능합니다"),
    INVALID_PASSWORD_FORMAT(HttpStatus.BAD_REQUEST, "VAL-4004", "비밀번호는 8자 이상이어야 하며, 영문과 숫자를 포함해야 합니다"),
    INVALID_SLUG_FORMAT(HttpStatus.BAD_REQUEST, "VAL-4005", "URL 형식이 올바르지 않습니다"),

    // File Upload Error (5xxx)
    FILE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE-5001", "파일 업로드에 실패했습니다"),
    FILE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "FILE-5002", "파일 크기가 너무 큽니다"),
    INVALID_FILE_TYPE(HttpStatus.BAD_REQUEST, "FILE-5003", "지원하지 않는 파일 형식입니다"),
    FILE_PROCESSING_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE-5004", "파일 처리 중 오류가 발생했습니다"),

    // Business Logic Error (6xxx)
    CANNOT_DELETE_OWN_COMMENT(HttpStatus.FORBIDDEN, "BIZ-6001", "다른 사용자의 댓글은 삭제할 수 없습니다"),
    CANNOT_EDIT_OWN_POST(HttpStatus.FORBIDDEN, "BIZ-6002", "다른 사용자의 게시글은 수정할 수 없습니다"),
    CANNOT_FOLLOW_SELF(HttpStatus.BAD_REQUEST, "BIZ-6003", "자기 자신을 팔로우할 수 없습니다"),
    PRIVATE_POST_ACCESS_DENIED(HttpStatus.FORBIDDEN, "BIZ-6004", "비공개 게시글입니다"),
    COMMENT_ALREADY_DELETED(HttpStatus.BAD_REQUEST, "BIZ-6005", "이미 삭제된 댓글입니다"),

    // Server Error (9xxx)
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "SRV-9001", "서버 내부 오류가 발생했습니다"),
    DATABASE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "SRV-9002", "데이터베이스 오류가 발생했습니다"),
    EXTERNAL_API_ERROR(HttpStatus.BAD_GATEWAY, "SRV-9003", "외부 API 호출 중 오류가 발생했습니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
