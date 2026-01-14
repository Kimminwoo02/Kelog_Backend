package com.kelog.domain.follow.service;

import com.kelog.domain.follow.repository.FollowRepository;
import com.kelog.domain.user.entity.User;
import com.kelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Follow 도메인 서비스
 * 팔로우 관련 도메인 규칙을 처리
 */
@Service
@RequiredArgsConstructor
public class FollowDomainService {

    private final FollowRepository followRepository;

    /**
     * 팔로우 가능 여부 확인
     */
    public void validateCanFollow(User follower, User following) {
        if (follower.getId().equals(following.getId())) {
            throw new CannotFollowSelfException(ErrorCode.CANNOT_FOLLOW_SELF.getMessage());
        }

        if (followRepository.existsByFollowerAndFollowing(follower, following)) {
            throw new AlreadyFollowingException(ErrorCode.ALREADY_FOLLOWING.getMessage());
        }
    }

    /**
     * 자기 자신을 팔로우할 수 없는 예외
     */
    public static class CannotFollowSelfException extends RuntimeException {
        public CannotFollowSelfException(String message) {
            super(message);
        }
    }

    /**
     * 이미 팔로우 중인 예외
     */
    public static class AlreadyFollowingException extends RuntimeException {
        public AlreadyFollowingException(String message) {
            super(message);
        }
    }
}
