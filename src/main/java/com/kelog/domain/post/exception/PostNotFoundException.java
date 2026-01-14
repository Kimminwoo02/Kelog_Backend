package com.kelog.domain.post.exception;

import com.kelog.global.exception.BaseException;
import com.kelog.global.exception.ErrorCode;

public class PostNotFoundException extends BaseException {

    public PostNotFoundException() {
        super(ErrorCode.POST_NOT_FOUND.getMessage(),
              ErrorCode.POST_NOT_FOUND.getHttpStatus(),
              ErrorCode.POST_NOT_FOUND.getCode());
    }

    public PostNotFoundException(String message) {
        super(message,
              ErrorCode.POST_NOT_FOUND.getHttpStatus(),
              ErrorCode.POST_NOT_FOUND.getCode());
    }

    public PostNotFoundException(Long postId) {
        super("게시글을 찾을 수 없습니다: " + postId,
              ErrorCode.POST_NOT_FOUND.getHttpStatus(),
              ErrorCode.POST_NOT_FOUND.getCode());
    }
}
