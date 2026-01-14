package com.kelog.domain.comment.exception;

import com.kelog.global.exception.BaseException;
import com.kelog.global.exception.ErrorCode;

public class CommentNotFoundException extends BaseException {

    public CommentNotFoundException() {
        super(ErrorCode.COMMENT_NOT_FOUND.getMessage(),
              ErrorCode.COMMENT_NOT_FOUND.getHttpStatus(),
              ErrorCode.COMMENT_NOT_FOUND.getCode());
    }

    public CommentNotFoundException(String message) {
        super(message,
              ErrorCode.COMMENT_NOT_FOUND.getHttpStatus(),
              ErrorCode.COMMENT_NOT_FOUND.getCode());
    }

    public CommentNotFoundException(Long commentId) {
        super("댓글을 찾을 수 없습니다: " + commentId,
              ErrorCode.COMMENT_NOT_FOUND.getHttpStatus(),
              ErrorCode.COMMENT_NOT_FOUND.getCode());
    }
}
