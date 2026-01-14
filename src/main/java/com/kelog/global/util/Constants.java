package com.kelog.global.util;

/**
 * 애플리케이션 전역 상수 관리 클래스
 *
 * @author Kelog Team
 * @since 1.0.0
 */
public final class Constants {

    private Constants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * API 관련 상수
     */
    public static final class Api {
        public static final String BASE_PATH = "/api";
        public static final String AUTH_PATH = BASE_PATH + "/auth";
        public static final String POSTS_PATH = BASE_PATH + "/posts";
        public static final String COMMENTS_PATH = BASE_PATH + "/comments";
        public static final String USERS_PATH = BASE_PATH + "/users";
        public static final String TAGS_PATH = BASE_PATH + "/tags";
        public static final String SERIES_PATH = BASE_PATH + "/series";
        public static final String FILES_PATH = BASE_PATH + "/files";

        private Api() {}
    }

    /**
     * HTTP 헤더 관련 상수
     */
    public static final class Headers {
        public static final String AUTHORIZATION = "Authorization";
        public static final String BEARER_PREFIX = "Bearer ";
        public static final String CONTENT_TYPE = "Content-Type";
        public static final String CONTENT_TYPE_JSON = "application/json";

        private Headers() {}
    }

    /**
     * JWT 관련 상수
     */
    public static final class Jwt {
        public static final String TOKEN_TYPE_CLAIM = "token_type";
        public static final String ACCESS_TOKEN_TYPE = "access";
        public static final String REFRESH_TOKEN_TYPE = "refresh";
        public static final String USER_ID_CLAIM = "user_id";
        public static final String AUTHORITIES_CLAIM = "authorities";

        private Jwt() {}
    }

    /**
     * 페이징 관련 상수
     */
    public static final class Pagination {
        public static final int DEFAULT_PAGE_SIZE = 20;
        public static final int MAX_PAGE_SIZE = 100;
        public static final int DEFAULT_PAGE_NUMBER = 0;
        public static final String DEFAULT_SORT_DIRECTION = "DESC";
        public static final String DEFAULT_SORT_BY = "createdAt";

        private Pagination() {}
    }

    /**
     * 파일 업로드 관련 상수
     */
    public static final class FileUpload {
        public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
        public static final String[] ALLOWED_IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
        public static final String[] ALLOWED_IMAGE_MIME_TYPES = {
            "image/jpeg", "image/png", "image/gif", "image/webp"
        };
        public static final String UPLOAD_DIR = "uploads";
        public static final String THUMBNAIL_DIR = "thumbnails";

        private FileUpload() {}
    }

    /**
     * Validation 메시지
     */
    public static final class ValidationMessages {
        // User
        public static final String USERNAME_REQUIRED = "사용자명은 필수입니다";
        public static final String USERNAME_SIZE = "사용자명은 3-20자여야 합니다";
        public static final String EMAIL_REQUIRED = "이메일은 필수입니다";
        public static final String EMAIL_INVALID = "올바른 이메일 형식이 아닙니다";
        public static final String PASSWORD_REQUIRED = "비밀번호는 필수입니다";
        public static final String PASSWORD_SIZE = "비밀번호는 8자 이상이어야 합니다";
        public static final String NAME_REQUIRED = "이름은 필수입니다";

        // Post
        public static final String POST_TITLE_REQUIRED = "제목은 필수입니다";
        public static final String POST_TITLE_SIZE = "제목은 500자를 초과할 수 없습니다";
        public static final String POST_CONTENT_REQUIRED = "내용은 필수입니다";
        public static final String POST_DESCRIPTION_SIZE = "설명은 1000자를 초과할 수 없습니다";

        // Comment
        public static final String COMMENT_CONTENT_REQUIRED = "댓글 내용은 필수입니다";
        public static final String COMMENT_CONTENT_SIZE = "댓글은 1000자를 초과할 수 없습니다";

        private ValidationMessages() {}
    }

    /**
     * 에러 메시지
     */
    public static final class ErrorMessages {
        // Authentication
        public static final String UNAUTHORIZED = "인증이 필요합니다";
        public static final String FORBIDDEN = "권한이 없습니다";
        public static final String INVALID_CREDENTIALS = "이메일 또는 비밀번호가 올바르지 않습니다";
        public static final String TOKEN_EXPIRED = "토큰이 만료되었습니다";
        public static final String INVALID_TOKEN = "유효하지 않은 토큰입니다";

        // Resource
        public static final String USER_NOT_FOUND = "사용자를 찾을 수 없습니다";
        public static final String POST_NOT_FOUND = "게시글을 찾을 수 없습니다";
        public static final String COMMENT_NOT_FOUND = "댓글을 찾을 수 없습니다";
        public static final String TAG_NOT_FOUND = "태그를 찾을 수 없습니다";
        public static final String SERIES_NOT_FOUND = "시리즈를 찾을 수 없습니다";

        // Duplicate
        public static final String DUPLICATE_EMAIL = "이미 사용 중인 이메일입니다";
        public static final String DUPLICATE_USERNAME = "이미 사용 중인 사용자명입니다";
        public static final String DUPLICATE_SLUG = "이미 사용 중인 URL입니다";

        // File
        public static final String FILE_UPLOAD_FAILED = "파일 업로드에 실패했습니다";
        public static final String FILE_TOO_LARGE = "파일 크기가 너무 큽니다";
        public static final String INVALID_FILE_TYPE = "지원하지 않는 파일 형식입니다";

        private ErrorMessages() {}
    }

    /**
     * Success 메시지
     */
    public static final class SuccessMessages {
        public static final String REGISTRATION_SUCCESS = "회원가입이 완료되었습니다";
        public static final String LOGIN_SUCCESS = "로그인되었습니다";
        public static final String LOGOUT_SUCCESS = "로그아웃되었습니다";
        public static final String POST_CREATED = "게시글이 작성되었습니다";
        public static final String POST_UPDATED = "게시글이 수정되었습니다";
        public static final String POST_DELETED = "게시글이 삭제되었습니다";
        public static final String COMMENT_CREATED = "댓글이 작성되었습니다";
        public static final String COMMENT_DELETED = "댓글이 삭제되었습니다";
        public static final String PROFILE_UPDATED = "프로필이 수정되었습니다";
        public static final String FOLLOW_SUCCESS = "팔로우했습니다";
        public static final String UNFOLLOW_SUCCESS = "언팔로우했습니다";

        private SuccessMessages() {}
    }

    /**
     * 정규표현식
     */
    public static final class Regex {
        public static final String EMAIL = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        public static final String USERNAME = "^[a-zA-Z0-9_-]{3,20}$";
        public static final String SLUG = "^[a-z0-9]+(?:-[a-z0-9]+)*$";
        public static final String PASSWORD = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{8,}$";

        private Regex() {}
    }

    /**
     * 기본값
     */
    public static final class Defaults {
        public static final String DEFAULT_AVATAR = "https://api.dicebear.com/7.x/avataaars/svg";
        public static final String DEFAULT_THUMBNAIL = "https://images.unsplash.com/photo-1499750310107-5fef28a66643";
        public static final int MIN_USERNAME_LENGTH = 3;
        public static final int MAX_USERNAME_LENGTH = 20;
        public static final int MIN_PASSWORD_LENGTH = 8;
        public static final int MAX_PASSWORD_LENGTH = 100;
        public static final int MAX_TITLE_LENGTH = 500;
        public static final int MAX_DESCRIPTION_LENGTH = 1000;
        public static final int MAX_BIO_LENGTH = 1000;
        public static final int MAX_COMMENT_LENGTH = 1000;

        private Defaults() {}
    }

    /**
     * 트렌딩 기간
     */
    public static final class TrendingPeriod {
        public static final String TODAY = "today";
        public static final String WEEK = "week";
        public static final String MONTH = "month";
        public static final long TODAY_HOURS = 24;
        public static final long WEEK_HOURS = 168; // 7 days
        public static final long MONTH_HOURS = 720; // 30 days

        private TrendingPeriod() {}
    }
}
