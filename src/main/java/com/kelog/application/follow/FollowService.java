package com.kelog.application.follow;

import com.kelog.domain.follow.entity.Follow;
import com.kelog.domain.follow.repository.FollowRepository;
import com.kelog.domain.follow.service.FollowDomainService;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.exception.UserNotFoundException;
import com.kelog.domain.user.repository.UserRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowService {

    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final FollowDomainService followDomainService;

    @Data
    @Builder
    public static class FollowResult {
        private boolean isFollowing;
        private Long followerCount;
        private Long followingCount;
    }

    /**
     * 팔로우
     */
    public FollowResult follow(Long followerId, String followingUsername) {
        User follower = userRepository.findById(followerId)
                .orElseThrow(UserNotFoundException::new);

        User following = userRepository.findByUsername(followingUsername)
                .orElseThrow(UserNotFoundException::new);

        // 도메인 규칙 검증
        followDomainService.validateCanFollow(follower, following);

        Follow follow = new Follow(follower, following);
        followRepository.save(follow);

        return buildFollowResult(follower, following, true);
    }

    /**
     * 언팔로우
     */
    public FollowResult unfollow(Long followerId, String followingUsername) {
        User follower = userRepository.findById(followerId)
                .orElseThrow(UserNotFoundException::new);

        User following = userRepository.findByUsername(followingUsername)
                .orElseThrow(UserNotFoundException::new);

        followRepository.deleteByFollowerAndFollowing(follower, following);

        return buildFollowResult(follower, following, false);
    }

    /**
     * 팔로우 여부 확인
     */
    @Transactional(readOnly = true)
    public boolean isFollowing(Long followerId, String followingUsername) {
        User follower = userRepository.findById(followerId)
                .orElseThrow(UserNotFoundException::new);

        User following = userRepository.findByUsername(followingUsername)
                .orElseThrow(UserNotFoundException::new);

        return followRepository.existsByFollowerAndFollowing(follower, following);
    }

    private FollowResult buildFollowResult(User follower, User following, boolean isFollowing) {
        Long followerCount = userRepository.countFollowersByUserId(following.getId());
        Long followingCount = userRepository.countFollowingByUserId(following.getId());

        return FollowResult.builder()
                .isFollowing(isFollowing)
                .followerCount(followerCount)
                .followingCount(followingCount)
                .build();
    }
}
