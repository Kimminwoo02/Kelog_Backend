package com.kelog.domain.user.exception;

import com.kelog.global.exception.BaseException;
import com.kelog.global.exception.ErrorCode;

public class UserNotFoundException extends BaseException {

    public UserNotFoundException() {
        super(ErrorCode.USER_NOT_FOUND.getMessage(),
              ErrorCode.USER_NOT_FOUND.getHttpStatus(),
              ErrorCode.USER_NOT_FOUND.getCode());
    }

    public UserNotFoundException(String message) {
        super(message,
              ErrorCode.USER_NOT_FOUND.getHttpStatus(),
              ErrorCode.USER_NOT_FOUND.getCode());
    }

    public UserNotFoundException(Long userId) {
        super("사용자를 찾을 수 없습니다: " + userId,
              ErrorCode.USER_NOT_FOUND.getHttpStatus(),
              ErrorCode.USER_NOT_FOUND.getCode());
    }
}
