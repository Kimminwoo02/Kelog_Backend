package com.kelog.domain.user.service;

import com.kelog.domain.user.repository.UserRepository;
import com.kelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * User 도메인 서비스
 * 단일 엔티티에 속하지 않는 도메인 로직을 처리
 */
@Service
@RequiredArgsConstructor
public class UserDomainService {

    private final UserRepository userRepository;

    /**
     * 이메일 중복 확인
     */
    public void validateEmailNotDuplicate(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(ErrorCode.DUPLICATE_EMAIL.getMessage());
        }
    }

    /**
     * 사용자명 중복 확인
     */
    public void validateUsernameNotDuplicate(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException(ErrorCode.DUPLICATE_USERNAME.getMessage());
        }
    }

    /**
     * 이메일 중복 예외
     */
    public static class DuplicateEmailException extends RuntimeException {
        public DuplicateEmailException(String message) {
            super(message);
        }
    }

    /**
     * 사용자명 중복 예외
     */
    public static class DuplicateUsernameException extends RuntimeException {
        public DuplicateUsernameException(String message) {
            super(message);
        }
    }
}
