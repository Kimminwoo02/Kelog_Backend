package com.kelog.domain.series.exception;

import com.kelog.global.exception.BaseException;
import com.kelog.global.exception.ErrorCode;

public class SeriesNotFoundException extends BaseException {

    public SeriesNotFoundException() {
        super(ErrorCode.SERIES_NOT_FOUND.getMessage(),
              ErrorCode.SERIES_NOT_FOUND.getHttpStatus(),
              ErrorCode.SERIES_NOT_FOUND.getCode());
    }

    public SeriesNotFoundException(String message) {
        super(message,
              ErrorCode.SERIES_NOT_FOUND.getHttpStatus(),
              ErrorCode.SERIES_NOT_FOUND.getCode());
    }

    public SeriesNotFoundException(Long seriesId) {
        super("시리즈를 찾을 수 없습니다: " + seriesId,
              ErrorCode.SERIES_NOT_FOUND.getHttpStatus(),
              ErrorCode.SERIES_NOT_FOUND.getCode());
    }
}
