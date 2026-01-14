package com.kelog.global.exception;

import org.springframework.http.HttpStatus;

/**
 * 리소스를 찾을 수 없을 때 발생하는 예외
 */
class ResourceNotFoundException extends BaseException {

    public ResourceNotFoundException(ErrorCode errorCode) {
        super(errorCode.getMessage(), errorCode.getHttpStatus(), errorCode.getCode());
    }

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String message, ErrorCode errorCode) {
        super(message, errorCode.getHttpStatus(), errorCode.getCode());
    }
}

/**
 * 중복된 리소스가 존재할 때 발생하는 예외
 */
class DuplicateResourceException extends BaseException {

    public DuplicateResourceException(ErrorCode errorCode) {
        super(errorCode.getMessage(), errorCode.getHttpStatus(), errorCode.getCode());
    }

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT, "DUPLICATE_RESOURCE");
    }
}

/**
 * 인증 관련 예외
 */
class UnauthorizedException extends BaseException {

    public UnauthorizedException(ErrorCode errorCode) {
        super(errorCode.getMessage(), errorCode.getHttpStatus(), errorCode.getCode());
    }

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }
}

/**
 * 권한 관련 예외
 */
class ForbiddenException extends BaseException {

    public ForbiddenException(ErrorCode errorCode) {
        super(errorCode.getMessage(), errorCode.getHttpStatus(), errorCode.getCode());
    }

    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, "FORBIDDEN");
    }
}

/**
 * 잘못된 요청 예외
 */
class BadRequestException extends BaseException {

    public BadRequestException(ErrorCode errorCode) {
        super(errorCode.getMessage(), errorCode.getHttpStatus(), errorCode.getCode());
    }

    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "BAD_REQUEST");
    }
}

/**
 * 파일 업로드 관련 예외
 */
class FileUploadException extends BaseException {

    public FileUploadException(ErrorCode errorCode) {
        super(errorCode.getMessage(), errorCode.getHttpStatus(), errorCode.getCode());
    }

    public FileUploadException(String message) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR, "FILE_UPLOAD_ERROR");
    }

    public FileUploadException(String message, Throwable cause) {
        super(message, cause, HttpStatus.INTERNAL_SERVER_ERROR, "FILE_UPLOAD_ERROR");
    }
}

/**
 * 비즈니스 로직 예외
 */
class BusinessException extends BaseException {

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage(), errorCode.getHttpStatus(), errorCode.getCode());
    }

    public BusinessException(String message, HttpStatus httpStatus) {
        super(message, httpStatus, "BUSINESS_ERROR");
    }
}
